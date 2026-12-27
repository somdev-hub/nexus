package com.nexus.core.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Security Configuration for Nexus Core Service with Suite Foundation
 * <p>
 * Implements FR-FOUND-001 through FR-FOUND-004:
 * - Organization context validation via X-Organization-ID header
 * - Suite role mapping (SUITE_RETAILER, SUITE_SUPPLIER, SUITE_LOGISTICS,
 * SUITE_ADMIN)
 * - Organization-scoped data access enforcement
 * - IAM user context consumption
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final OrganizationContextFilter organizationContextFilter;

    /**
     * CORS Configuration Source
     * Allows requests from frontend applications
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:3001",
                "http://localhost:3002", "http://localhost:8080"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Security Filter Chain Configuration
     * <p>
     * Security Chain:
     * 1. CORS enabled
     * 2. CSRF disabled (stateless API, no session)
     * 3. Stateless session management
     * 4. Exception handling (401/403 errors)
     * 5. OAuth2 Resource Server (for Keycloak JWT validation)
     * 6. Organization context filter (validates X-Organization-ID header)
     * 7. Public endpoints: actuator, swagger
     * 8. All other requests require authentication
     */
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) {
        http
                // Enable CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Disable CSRF for stateless API
                .csrf(AbstractHttpConfigurer::disable)
                // Stateless session management
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Exception handling
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((_, response, _) -> response.sendError(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase()))
                        .accessDeniedHandler((_, response, _) -> response.sendError(HttpStatus.FORBIDDEN.value(), HttpStatus.FORBIDDEN.getReasonPhrase())))
                // OAuth2 Resource Server support (Keycloak JWT validation)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new SuiteJwtAuthenticationConverter())))
                // Authorization rules
                .authorizeHttpRequests((authz) -> authz
                        // Common public endpoints (actuator, swagger, etc.) + Core-specific public endpoints
                        .requestMatchers(PublicUrlMatchers.all()).permitAll()
                        // Machine-to-machine AI tool endpoints: a service token is required.
                        // They act for an organization, so a normal user token must never reach them.
                        .requestMatchers(PublicUrlMatchers.INTERNAL_SERVICE_ENDPOINTS)
                        .hasAuthority("ROLE_" + InternalServiceRole.ROLE)
                        // All other requests require authentication
                        .anyRequest().authenticated())
                // Add organization context filter before default filter
                .addFilterBefore(organizationContextFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}