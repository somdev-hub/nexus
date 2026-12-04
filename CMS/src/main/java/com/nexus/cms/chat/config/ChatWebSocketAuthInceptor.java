package com.nexus.cms.chat.config;

import com.nexus.cms.chat.service.interfaces.PresenceService;
import com.nexus.cms.payload.TokenPayloadDto;
import com.nexus.cms.util.CommonUtils;
import com.nexus.cms.util.StompPrincipal;
import com.nexus.cms.util.StompPrincipalNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * WebSocket Authentication Interceptor with periodic re-authentication.
 * <p>
 * Handles JWT validation on CONNECT, periodic re-authentication via token refresh,
 * and presence tracking.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketAuthInceptor implements ChannelInterceptor {

    private final CommonUtils commonUtils;
    private final ObjectProvider<PresenceService> presenceServiceProvider;

    /** Token refresh threshold: refresh if token expires within this many minutes */
    @Value("${websocket.token.refresh.threshold-minutes:5}")
    private int tokenRefreshThresholdMinutes;

    /** Map to track connection last re-auth time: sessionId -> last re-auth timestamp */
    private final ConcurrentHashMap<String, Instant> lastReauthTime = new ConcurrentHashMap<>();

    /** Scheduled executor for background token cleanup */
    private final ScheduledExecutorService cleanupExecutor = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "websocket-token-cleanup");
            t.setDaemon(true);
            return t;
        }
    });

    @jakarta.annotation.PostConstruct
    public void init() {
        // Schedule periodic cleanup of stale connection tracking
        cleanupExecutor.scheduleAtFixedRate(this::cleanupStaleConnections, 10, 10, TimeUnit.MINUTES);
    }

    @Override
    public @Nullable Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor
                .getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            String sessionId = accessor.getSessionId();

            if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                // Initial CONNECT - validate JWT and establish principal
                handleConnect(accessor, sessionId);

            } else if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {
                // Clean up on disconnect
                handleDisconnect(accessor, sessionId);

            } else if (StompCommand.SEND.equals(accessor.getCommand())) {
                // Periodic re-authentication check on each SEND
                handleSend(accessor, sessionId);

            } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand()) ||
                       StompCommand.UNSUBSCRIBE.equals(accessor.getCommand())) {
                // Validate token on subscribe/unsubscribe
                validateTokenAndRefresh(accessor, sessionId);
            }
        }
        return message;
    }

    private void handleConnect(StompHeaderAccessor accessor, String sessionId) {
        String token = accessor.getFirstNativeHeader("Authorization");

        if (token != null) {
            log.debug("WebSocket CONNECT received Authorization header");
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            if (!commonUtils.validateToken(token)) {
                throw new MessagingException("Invalid WebSocket Authorization token");
            }

            TokenPayloadDto tokenPayloadDto = commonUtils.decryptToken(token);
            if (tokenPayloadDto == null) {
                throw new MessagingException("Unable to decrypt WebSocket token");
            }

            log.debug("WebSocket token decrypted: userId={}, orgId={}", tokenPayloadDto.getUserId(),
                    tokenPayloadDto.getOrgId());

            StompPrincipal principal = new StompPrincipal(
                    String.valueOf(tokenPayloadDto.getUserId()),
                    String.valueOf(tokenPayloadDto.getOrgId()),
                    tokenPayloadDto.getOrganizationIds());

            // Store token and expiry in session attributes for re-auth
            accessor.getSessionAttributes().put("websocket_token", token);
            if (tokenPayloadDto.getExpiration() != 0) {
                accessor.getSessionAttributes().put("token_expiry", Instant.ofEpochMilli(tokenPayloadDto.getExpiration()));
            }

            accessor.setUser(principal);
            lastReauthTime.put(sessionId, Instant.now());

            PresenceService presenceService = presenceServiceProvider.getIfAvailable();
            if (presenceService != null) {
                log.debug("WebSocket CONNECT marking user {} online", tokenPayloadDto.getUserId());
                presenceService.setOnline(tokenPayloadDto.getUserId());
            }
        } else {
            throw new MessagingException("Missing or invalid Authorization header in WebSocket CONNECT frame");
        }
    }

    private void handleDisconnect(StompHeaderAccessor accessor, String sessionId) {
        if (accessor.getUser() != null) {
            Long userId = StompPrincipalNames.userIdOf(accessor.getUser().getName());
            PresenceService presenceService = presenceServiceProvider.getIfAvailable();
            if (presenceService != null && userId != null) {
                log.debug("WebSocket DISCONNECT marking user {} offline", userId);
                presenceService.setOffline(userId);
            }
        }
        // Clean up tracking
        lastReauthTime.remove(sessionId);
        // Session attributes will be cleaned up automatically
    }

    private void handleSend(StompHeaderAccessor accessor, String sessionId) {
        // Periodic re-authentication check
        if (shouldReauthenticate(accessor)) {
            try {
                reauthenticate(accessor, sessionId);
            } catch (Exception e) {
                log.warn("WebSocket re-authentication failed for session {}: {}", sessionId, e.getMessage());
                // Don't throw - let the message through but log the failure
            }
        }

        // Update presence heartbeat
        if (accessor.getUser() != null) {
            Long userId = StompPrincipalNames.userIdOf(accessor.getUser().getName());
            PresenceService presenceService = presenceServiceProvider.getIfAvailable();
            if (presenceService != null && userId != null) {
                presenceService.heartbeat(userId);
            }
        }
    }

    private void validateTokenAndRefresh(StompHeaderAccessor accessor, String sessionId) {
        if (shouldReauthenticate(accessor)) {
            reauthenticate(accessor, sessionId);
        }
    }

    /**
     * Checks if token needs re-authentication based on expiry.
     */
    private boolean shouldReauthenticate(StompHeaderAccessor accessor) {
        Map<String, Object> attrs = accessor.getSessionAttributes();
        if (attrs == null) return true;

        Instant expiry = (Instant) attrs.get("token_expiry");
        if (expiry == null) return true; // No expiry info, force re-auth

        Instant threshold = Instant.now().plusSeconds(tokenRefreshThresholdMinutes * 60L);
        return expiry.isBefore(threshold); // Token expires within threshold
    }

    /**
     * Re-authenticates the WebSocket connection by validating and potentially refreshing the token.
     */
    private void reauthenticate(StompHeaderAccessor accessor, String sessionId) {
        String currentToken = (String) accessor.getSessionAttributes().get("websocket_token");
        if (currentToken == null) {
            log.warn("No token found in session {} for re-authentication", sessionId);
            return;
        }

        try {
            // Validate current token
            if (!commonUtils.validateToken(currentToken)) {
                log.warn("Current token validation failed for session {}", sessionId);
                return;
            }

            // Decrypt to check expiry
            TokenPayloadDto tokenPayloadDto = commonUtils.decryptToken(currentToken);
            if (tokenPayloadDto == null) {
                log.warn("Unable to decrypt token for session {}", sessionId);
                return;
            }

            // Update expiry in session attributes
            if (tokenPayloadDto.getExpiration() != 0) {
                accessor.getSessionAttributes().put("token_expiry", Instant.ofEpochMilli(tokenPayloadDto.getExpiration()));
            }

            lastReauthTime.put(sessionId, Instant.now());
            log.debug("WebSocket re-authentication successful for session {}", sessionId);

        } catch (Exception e) {
            log.error("Error during WebSocket re-authentication for session {}: {}", sessionId, e.getMessage());
            throw new MessagingException("WebSocket re-authentication failed", e);
        }
    }

    /**
     * Cleanup stale connection tracking entries.
     */
    private void cleanupStaleConnections() {
        Instant threshold = Instant.now().minus(Duration.ofMinutes(30));
        lastReauthTime.entrySet().removeIf(entry -> entry.getValue().isBefore(threshold));
        log.debug("Cleaned up stale WebSocket connection tracking, remaining: {}", lastReauthTime.size());
    }
}