package com.nexus.nexusbuddy.security;

/**
 * Centralized definition of public (permitAll) URL patterns for the NexusBuddy service.
 *
 * <p>All endpoints listed here do not require a Keycloak JWT and are accessible without
 * authentication. Grouping them in a single place keeps {@link SecurityConfig} focused on the
 * filter-chain wiring and makes it easy to audit which routes are publicly exposed.
 */
public final class PublicUrlMatchers {

  private PublicUrlMatchers() {
    // Utility class - not instantiable
  }

  /** General public / infrastructure endpoints. */
  public static final String[] PUBLIC_ENDPOINTS = {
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
    return PUBLIC_ENDPOINTS.clone();
  }
}
