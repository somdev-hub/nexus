package com.nexus.iam.security;

import com.nexus.iam.dto.LoginResponse;
import com.nexus.iam.repository.UserRepository;
import com.nexus.iam.service.interfaces.KeycloakAuthenticationService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Utility class for authentication-related operations using Keycloak.
 *
 * <p>This centralizes auth header construction, generic-service-account token retrieval, and
 * stateless Keycloak JWT validation/extraction used by the IAM service and its callers.
 *
 * <p>Usage: - {@link #buildJsonHeaders(String)} — JSON content-type headers with Bearer token -
 * {@link #buildMultipartHeaders(String)} — multipart content-type headers with Bearer token -
 * {@link #validateToken(String)} — validate a Keycloak JWT via JWKS - {@link
 * #extractUserIdFromDatabase(String)} — extract database userId from a Keycloak JWT
 *
 * <p>When no auth token is provided, a service-account bearer token is obtained from Keycloak using
 * the configured generic user credentials.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationUtil {

    private final JwtDecoder jwtDecoder;
    private final WebConstants webConstants;
    private final UserRepository userRepository;
    private final ObjectProvider<KeycloakAuthenticationService> keycloakAuthenticationServices;

    // ==================== Auth header construction ====================

    /**
     * Build JSON request headers. If {@code authToken} is empty, obtains a service-account bearer
     * token from Keycloak using the generic user credentials.
     */
    public Map<String, String> buildJsonHeaders(String authToken) {
        Map<String, String> headers = new ConcurrentHashMap<>();
        headers.put(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        if (authToken != null && !authToken.isEmpty()) {
            headers.put(HttpHeaders.AUTHORIZATION, asBearerToken(authToken));
        } else {
            String bearerToken = obtainGenericServiceToken();
            if (bearerToken != null) {
                headers.put(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken);
            } else {
                log.error("Failed to obtain generic user token for auth headers");
            }
        }
        return headers;
    }

    /**
     * Build multipart request headers. If {@code authToken} is empty, obtains a service-account bearer
     * token from Keycloak using the generic user credentials.
     */
    public Map<String, String> buildMultipartHeaders(String authToken) {
        Map<String, String> headers = new ConcurrentHashMap<>();
        // For multipart, Content-Type is set automatically with boundary by the client
        if (authToken != null && !authToken.isEmpty()) {
            headers.put(HttpHeaders.AUTHORIZATION, asBearerToken(authToken));
        } else {
            String bearerToken = obtainGenericServiceToken();
            if (bearerToken != null) {
                headers.put(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken);
            } else {
                log.error("Failed to obtain generic user token for multipart auth headers");
            }
        }
        return headers;
    }

    /**
     * Normalize a raw Keycloak access token into an HTTP {@code Authorization} header value.
     *
     * <p>Downstream services validate the {@code Bearer <token>} scheme, so a token passed without
     * the prefix (e.g. {@code loginResponse.getAccessToken()}) would be rejected with 401. Callers
     * that already forward a full header value ({@code Bearer <token>}) are left untouched.
     */
    private String asBearerToken(String token) {
        return token.regionMatches(true, 0, "Bearer ", 0, "Bearer ".length())
                ? token
                : "Bearer " + token;
    }

    /**
     * Obtain a service-account access token from Keycloak using the configured generic user
     * credentials.
     *
     * @return the access token, or null if authentication failed
     */
    private String obtainGenericServiceToken() {
        KeycloakAuthenticationService authenticationService =
                keycloakAuthenticationServices.getIfAvailable();
        if (authenticationService == null) {
            log.error("KeycloakAuthenticationService is not available");
            return null;
        }
        ResponseEntity<LoginResponse> loginResponse =
                authenticationService.login(
                        webConstants.getGenericUserId(), webConstants.getGenericPassword());
        if (loginResponse.getStatusCode().is2xxSuccessful() && loginResponse.getBody() != null) {
            return loginResponse.getBody().getAccessToken();
        }
        log.error(
                "Failed to obtain generic user token. Status: {}, Body: {}",
                loginResponse.getStatusCode(),
                loginResponse.getBody());
        return null;
    }

    // ==================== Keycloak JWT validation & extraction ====================

    /**
     * Validate JWT token against Keycloak JWKS. Checks signature, expiration, and issuer.
     */
    public boolean validateToken(String token) {
        try {
            Jwt jwt =
                    jwtDecoder.decode(token != null && token.startsWith("Bearer ") ? token.substring(7) : token);
            log.debug("Token validation successful for user: {}", jwt.getClaimAsString("sub"));
            return true;
        } catch (Exception e) {
            log.warn("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extract database user ID from JWT token. Attempts multiple strategies: 1. First checks for
     * custom 'userId' claim (if added by Keycloak mapper) 2. Falls back to extracting keycloakId (sub
     * claim) and looking up in database.
     *
     * @param token JWT token
     * @return Database user ID (Long), or null if not found
     */
    public Long extractUserIdFromDatabase(String token) {
        try {
            Jwt jwt =
                    jwtDecoder.decode(token != null && token.startsWith("Bearer ") ? token.substring(7) : token);

            // Strategy 1: Check for custom userId claim (if Keycloak mapper is configured)
            Object userIdClaim = jwt.getClaims().get("userId");
            if (userIdClaim != null) {
                try {
                    return Long.valueOf(userIdClaim.toString());
                } catch (NumberFormatException e) {
                    log.debug("Custom userId claim found but not a valid Long: {}", userIdClaim);
                }
            }

            // Strategy 2: Extract keycloakId and look up in database
            String keycloakId = jwt.getClaimAsString("sub");
            if (keycloakId != null && userRepository != null) {
                var user = userRepository.findByKeycloakId(keycloakId);
                if (user.isPresent()) {
                    return user.get().getId();
                } else {
                    log.warn("User not found in database for keycloakId: {}", keycloakId);
                }
            }

            log.error("Could not extract database userId from token");
            return null;
        } catch (Exception e) {
            log.error("Error extracting database user ID from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract preferred username from JWT.
     */
    public String extractUsername(String token) {
        try {
            Jwt jwt = jwtDecoder.decode(token);
            return jwt.getClaimAsString("preferred_username");
        } catch (Exception e) {
            log.error("Error extracting username from token: {}", e.getMessage());
            return null;
        }
    }
}
