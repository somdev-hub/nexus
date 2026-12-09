package com.nexus.cms.chat.security;

import com.nexus.cms.chat.entities.ChatConversationParticipant;
import com.nexus.cms.payload.TokenPayloadDto;
import com.nexus.cms.util.CommonUtils;
import com.nexus.cms.util.StompPrincipal;
import com.nexus.cms.util.StompPrincipalNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

/**
 * Resolves and enforces who a chat request is acting as.
 *
 * <p>Both REST and WebSocket callers used to be trusted for the ids they supplied (the REST gateway
 * forwards {@code participantId} and {@code orgId} as query parameters). That let a caller send a
 * message as another user, or act for another organisation. This service is the single place that
 * answers the identity question, always from a validated token:
 * <ul>
 *   <li>REST: the forwarded {@code Authorization} header is decrypted through IAM, exactly like the
 *       WebSocket CONNECT frame already does.</li>
 *   <li>WebSocket: the {@link StompPrincipal} established on CONNECT.</li>
 * </ul>
 *
 * <p>Whatever the client sent in the body is treated as a claim to be checked, never as a fact.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatIdentityService {

    private final CommonUtils commonUtils;

    /**
     * Resolve the caller from the bearer token forwarded by the gateway.
     *
     * @param authorization the {@code Authorization} header value
     * @return the resolved identity
     * @throws ResponseStatusException 401 when the header is missing or the token is invalid
     */
    public ChatIdentity requireFromAuthorization(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing Authorization header");
        }
        TokenPayloadDto payload;
        try {
            payload = commonUtils.decryptToken(authorization);
        } catch (Exception e) {
            log.warn("Chat identity resolution failed: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        if (payload == null || payload.getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        return new ChatIdentity(
                payload.getUserId(),
                payload.getOrgId(),
                payload.getEmail(),
                payload.getOrganizationIds() != null ? payload.getOrganizationIds() : List.of());
    }

    /**
     * Resolve the caller from either the forwarded bearer token (REST) or the established STOMP
     * principal (WebSocket), preferring the token because it carries the organisation claims.
     *
     * @param authorization the {@code Authorization} header value, may be null
     * @param principal     the request principal, may be null
     * @return the resolved identity
     * @throws ResponseStatusException 401 when neither source can identify the caller
     */
    public ChatIdentity requireFromAuthorizationOrPrincipal(String authorization, Principal principal) {
        if (authorization != null && !authorization.isBlank()) {
            return requireFromAuthorization(authorization);
        }
        if (principal != null) {
            return requireFromPrincipal(principal);
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing credentials");
    }

    /**
     * Resolve the caller from an established STOMP principal.
     *
     * @param principal the STOMP principal ({@code userId:orgId})
     * @return the resolved identity
     * @throws ResponseStatusException 401 when the principal is missing or not numeric
     */
    public ChatIdentity requireFromPrincipal(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing principal");
        }
        Long userId = StompPrincipalNames.userIdOf(principal.getName());
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Principal is not a chat user");
        }
        Long orgId = StompPrincipalNames.orgIdOf(principal.getName());
        List<Long> organizations = principal instanceof StompPrincipal stomp
                ? stomp.organizations()
                : List.of();
        return new ChatIdentity(userId, orgId, null, organizations);
    }

    /**
     * Verify that a conversation participant row really belongs to the resolved identity.
     *
     * @param participant   the participant row the caller claims to be
     * @param identity      the resolved identity
     * @param requestedOrgId the organisation the caller says it is acting for, may be null
     * @throws ResponseStatusException 403 when any of the identifiers disagree
     */
    public void assertParticipantMatches(ChatConversationParticipant participant,
            ChatIdentity identity, Long requestedOrgId) {
        if (participant == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant in this conversation");
        }
        if (!participant.getParticipantId().equals(identity.userId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Participant does not match the token");
        }

        Long participantOrgId = participant.getOrgId();
        if (requestedOrgId != null) {
            if (participantOrgId != null && !participantOrgId.equals(requestedOrgId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Organisation does not match the participant");
            }
            if (!identity.mayActFor(requestedOrgId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Token does not belong to that organisation");
            }
        }

        // Note: participant email is intentionally not enforced here. The participant
        // id check above already proves the caller owns this participant row. Email
        // values in legacy participant rows may be placeholders (e.g. user<N>@nexus.local)
        // that do not match the Keycloak email, and must not block legitimate users.
    }
}
