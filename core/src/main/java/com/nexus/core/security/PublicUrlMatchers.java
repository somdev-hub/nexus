package com.nexus.core.security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Centralized definition of public (permitAll) URL patterns for the Core service.
 *
 * <p>All endpoints listed here do not require a Keycloak JWT and are accessible without
 * authentication. Grouping them in a single place keeps {@link SecurityConfig} focused on the
 * filter-chain wiring and makes it easy to audit which routes are publicly exposed.
 *
 * <p><b>Note:</b> the AI tool endpoints ({@code /core/ai-tools/**} and
 * {@code /core/chat-tools/**}) are deliberately <em>not</em> public. They are machine-to-machine
 * endpoints and require a service token carrying the {@code INTERNAL_SERVICE} role, because they
 * act for a specific organization whose id must never be taken from a caller-supplied parameter.
 */
public final class PublicUrlMatchers {

  private PublicUrlMatchers() {
    // Utility class - not instantiable
  }

  /** Core-specific public endpoints. */
  public static final String[] CORE_PUBLIC_ENDPOINTS = {
    "/core/public/**"
  };

  /** General public / infrastructure endpoints. */
  public static final String[] PUBLIC_ENDPOINTS = {
    "/actuator/**",
    "/swagger-ui/**",
    "/v3/api-docs/**"
  };

  /**
   * Machine-to-machine endpoints. These require an authenticated service token with the
   * {@code INTERNAL_SERVICE} role; they never accept an organization id from the caller.
   */
  public static final String[] INTERNAL_SERVICE_ENDPOINTS = {
    "/core/ai-tools/**",
    "/core/chat-tools/**"
  };

  /**
   * Combined list of all public URL patterns permitted without authentication.
   *
   * @return array of all public request matcher patterns
   */
  public static String[] all() {
    List<String> combined = new ArrayList<>();
    Collections.addAll(combined, CORE_PUBLIC_ENDPOINTS);
    Collections.addAll(combined, PUBLIC_ENDPOINTS);
    return combined.toArray(new String[0]);
  }
}
