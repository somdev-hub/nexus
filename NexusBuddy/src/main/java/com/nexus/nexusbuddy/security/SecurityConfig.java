package com.nexus.nexusbuddy.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security Configuration for NexusBuddy Service
 *
 * <p>Architecture: - Stateless session management (JWT-based) - OAuth2 Resource Server support for
 * Keycloak integration (RS256 tokens validated via JWKS) - Method-level security with {@code
 * @PreAuthorize} and {@code @PostAuthorize}
 *
 * <p>Authentication is Keycloak-only. All bearer tokens are validated against Keycloak's public
 * keys (JWKS endpoint) through the configured JwtDecoder. No local/custom JWT minting or
 * legacy password-based authentication is performed here.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

  /**
   * CORS Configuration Source Allows requests from frontend applications
   *
   * <p>Allowed Origins: - http://localhost:3000 (React dev server) - http://localhost:8080 (Angular
   * dev server)
   *
   * <p>Allowed Methods: GET, POST, PUT, DELETE, OPTIONS, PATCH Credentials: Allowed
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(
        Arrays.asList("http://localhost:3000", "http://localhost:3001", "http://localhost:3002", "http://localhost:8080"));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
    configuration.setAllowedHeaders(List.of("*"));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  /**
   * JWT authentication converter that maps Keycloak realm/client roles to {@code ROLE_*} authorities.
   * Without it a client_credentials token would be authenticated but carry no roles.
   */
  @Bean
  public org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter keycloakJwtAuthenticationConverter() {
    org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter converter =
        new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleAuthoritiesConverter());
    return converter;
  }

  /**
   * Security Filter Chain Configuration
   *
   * <p>KEYCLOAK ONLY: - CORS enabled - CSRF disabled (stateless API, no session) - Stateless
   * session management - Exception handling (401/403 errors) - OAuth2 Resource Server (Keycloak
   * JWT validation via JWKS) - Public endpoints: actuator, swagger - All other requests require
   * a valid Keycloak JWT
   */
  @Bean
  public SecurityFilterChain filterChain(org.springframework.security.config.annotation.web.builders.HttpSecurity http) throws Exception {
    http
        // Enable CORS
        .cors(Customizer.withDefaults())

        // Disable CSRF for stateless API
        .csrf(AbstractHttpConfigurer::disable)

        // Stateless session management
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

        // Exception handling
        .exceptionHandling(
            exception ->
                exception
                    .authenticationEntryPoint(
                        (request, response, authException) -> {
                          response.sendError(HttpStatus.UNAUTHORIZED.value(), "Unauthorized");
                        })
                    .accessDeniedHandler(
                        (request, response, accessDeniedException) -> {
                          response.sendError(HttpStatus.FORBIDDEN.value(), "Forbidden");
                        }))

        // OAuth2 Resource Server support (Keycloak)
        // Validates JWT tokens signed by Keycloak via the JWKS endpoint
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtAuthenticationConverter())))

        // Authorization rules
        .authorizeHttpRequests(
            (authz) ->
                authz
                    // Public endpoints
                    .requestMatchers(com.nexus.nexusbuddy.security.PublicUrlMatchers.all())
                    .permitAll()
                    // Machine-to-machine calls: only the internal service account may reach them.
                    .requestMatchers("/nexusbuddy/api/internal/**")
                    .hasAuthority("ROLE_INTERNAL_SERVICE")
                    // All other requests require a valid Keycloak JWT
                    .anyRequest()
                    .authenticated());

    return http.build();
  }
}
