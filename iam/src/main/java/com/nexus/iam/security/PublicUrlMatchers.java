package com.nexus.iam.security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Centralized definition of public (permitAll) URL patterns for the IAM service.
 *
 * <p>All endpoints listed here do not require a Keycloak JWT and are accessible without
 * authentication. Grouping them in a single place keeps {@link SecurityConfig} focused on the
 * filter-chain wiring and makes it easy to audit which routes are publicly exposed.
 *
 * <p>Authentication is Keycloak-only; none of these endpoints mint or validate local/custom JWTs.
 */
public final class PublicUrlMatchers {

    private PublicUrlMatchers() {
        // Utility class - not instantiable
    }

    /**
     * Keycloak-based authentication endpoints (login, register, refresh, verify, decrypt).
     */
    public static final String[] AUTH_ENDPOINTS = {
            "/iam/auth/register",
            "/iam/auth/register/applicant",
            "/iam/auth/login/applicant",
            "/iam/auth/refresh/applicant",
            "/iam/auth/login",
            "/iam/auth/refresh",
            "/iam/auth/verify",
            "/iam/auth/decrypt",
            "/iam/auth/**"
    };

    /**
     * OAuth2 / Keycloak redirect and callback endpoints.
     */
    public static final String[] OAUTH2_ENDPOINTS = {
            "/iam/auth/oauth2/callback",
            "/iam/auth/oauth2/auth-url",
            "/iam/auth/oauth2/refresh",
            "/iam/auth/oauth2/validate-and-sync"
    };

    /**
     * General public / infrastructure endpoints.
     */
    public static final String[] PUBLIC_ENDPOINTS = {
            "/iam/public/**",
            "/actuator/**",
            "/swagger-ui/**",
            "/v3/api-docs/**"
    };

    /**
     * Combined list of all public URL patterns permitted without authentication.
     *
     * @return array of all public request matcher patterns
     */
    public static String[] all() {
        List<String> combined = new ArrayList<>();
        Collections.addAll(combined, AUTH_ENDPOINTS);
        Collections.addAll(combined, OAUTH2_ENDPOINTS);
        Collections.addAll(combined, PUBLIC_ENDPOINTS);
        return combined.toArray(new String[0]);
    }
}
