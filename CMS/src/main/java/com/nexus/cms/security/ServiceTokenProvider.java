package com.nexus.cms.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.cms.config.HttpClients;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.time.Instant;

/**
 * Caches a Keycloak service token for calls to NexusBuddy's internal endpoint.
 *
 * <p>The {@code nexus-internal} confidential client authenticates with
 * {@code client_credentials}. Its service account owns {@code INTERNAL_SERVICE}, the only role the
 * internal endpoints accept.
 */
@Component
@Slf4j
public class ServiceTokenProvider {

    private static final long EXPIRY_SKEW_SECONDS = 30L;

    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;
    private final HttpClients httpClients;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private volatile String cachedToken;
    private volatile Instant expiresAt = Instant.EPOCH;

    public ServiceTokenProvider(
            @Value("${nexus.internal.token-url:http://localhost:9090/realms/nexus/protocol/openid-connect/token}") String tokenUrl,
            @Value("${nexus.internal.client-id:nexus-internal}") String clientId,
            @Value("${nexus.internal.client-secret:}") String clientSecret,
            HttpClients httpClients) {
        this.tokenUrl = tokenUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.httpClients = httpClients;
    }

    public synchronized String getToken() {
        Instant now = Instant.now();
        if (cachedToken != null && now.isBefore(expiresAt.minusSeconds(EXPIRY_SKEW_SECONDS))) {
            return cachedToken;
        }
        if (clientSecret == null || clientSecret.isBlank()) {
            throw new IllegalStateException(
                    "nexus.internal.client-secret is not configured; CMS cannot call NexusBuddy");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        try {
            String body = httpClients.create().post()
                    .uri(tokenUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);

            JsonNode node = objectMapper.readTree(body == null ? "{}" : body);
            String token = node.path("access_token").asText(null);
            if (token == null || token.isBlank()) {
                throw new IllegalStateException("Keycloak returned no access_token for " + clientId);
            }
            long expiresIn = node.path("expires_in").asLong(60L);
            cachedToken = token;
            expiresAt = now.plusSeconds(Math.max(expiresIn, EXPIRY_SKEW_SECONDS + 1));
            log.debug("Obtained internal service token (expires in {}s)", expiresIn);
            return token;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to obtain internal service token from " + tokenUrl, e);
        }
    }
}
