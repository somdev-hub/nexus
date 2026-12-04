package com.nexus.core.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Utility class for validating and extracting data from Keycloak JWT tokens
 *
 * <p>This can be used across all microservices for stateless JWT validation without requiring
 * database lookups or network calls to Keycloak.
 *
 * <p>Usage in microservices: - Validate token: keycloakTokenUtil.validateToken(token) - Extract
 * Keycloak ID (hexadecimal UUID): keycloakTokenUtil.extractKeycloakId(token) - Extract roles:
 * keycloakTokenUtil.extractRoles(token)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationUtil {

    private final JwtDecoder jwtDecoder;

    /**
     * Validate JWT token against Keycloak JWKS Checks signature, expiration, and issuer
     */
    public boolean validateToken(String token) {
        try {
            Jwt jwt = jwtDecoder.decode(token != null && token.startsWith("Bearer ") ? token.substring(7) : token);
            log.debug("Token validation successful for user: {}", jwt.getClaimAsString("sub"));
            return true;
        } catch (Exception e) {
            log.warn("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extract user ID (Keycloak subject - hexadecimal UUID) from JWT
     */
    public String extractKeycloakId(String token) {
        try {
            Jwt jwt = jwtDecoder.decode(token != null && token.startsWith("Bearer ") ? token.substring(7) : token);
            return jwt.getClaimAsString("sub");
        } catch (Exception e) {
            log.error("Error extracting Keycloak ID from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract email from JWT
     */
    public String extractEmail(String token) {
        try {
            Jwt jwt = jwtDecoder.decode(token);
            return jwt.getClaimAsString("email");
        } catch (Exception e) {
            log.error("Error extracting email from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract preferred username from JWT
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

    /**
     * Extract roles from JWT token Reads from resource_access.<client-id>.roles claim
     */
    @SuppressWarnings("unchecked")
    public Set<String> extractRoles(String token) {
        try {
            Jwt jwt = jwtDecoder.decode(token);
            Set<String> roles = new HashSet<>();

            // Extract from resource_access.<client-id>.roles
            Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
            if (resourceAccess != null) {
                // Try common client IDs
                String[] clientIds = {"core-client", "iam-client", "nexus-client"};
                for (String clientId : clientIds) {
                    Map<String, Object> clientRoles = (Map<String, Object>) resourceAccess.get(clientId);
                    if (clientRoles != null) {
                        Collection<String> roleList = (Collection<String>) clientRoles.get("roles");
                        if (roleList != null) {
                            roles.addAll(roleList);
                        }
                    }
                }
            }

            // Fallback to realm_access.roles
            if (roles.isEmpty()) {
                Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
                if (realmAccess != null) {
                    Collection<String> realmRoles = (Collection<String>) realmAccess.get("roles");
                    if (realmRoles != null) {
                        roles.addAll(realmRoles);
                    }
                }
            }

            log.debug("Extracted roles from token: {}", roles);
            return roles;

        } catch (Exception e) {
            log.error("Error extracting roles from token: {}", e.getMessage());
            return new HashSet<>();
        }
    }

    /**
     * Check if token has specific role
     */
    public boolean hasRole(String token, String roleName) {
        Set<String> roles = extractRoles(token);
        return roles.contains(roleName);
    }

    /**
     * Check if token has any of the specified roles
     */
    public boolean hasAnyRole(String token, String... roleNames) {
        Set<String> roles = extractRoles(token);
        for (String roleName : roleNames) {
            if (roles.contains(roleName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get token expiration time (Unix timestamp in seconds)
     */
    public Long getExpirationTime(String token) {
        try {
            Jwt jwt = jwtDecoder.decode(token);
            return Objects.requireNonNull(jwt.getExpiresAt()).getEpochSecond();
        } catch (Exception e) {
            log.error("Error extracting expiration from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Check if token is expired
     */
    public boolean isTokenExpired(String token) {
        try {
            Long expirationTime = getExpirationTime(token);
            if (expirationTime == null) {
                return true;
            }
            return System.currentTimeMillis() / 1000 > expirationTime;
        } catch (Exception e) {
            log.error("Error checking token expiration: {}", e.getMessage());
            return true;
        }
    }
}
