package com.nexus.iam.security;

import lombok.RequiredArgsConstructor;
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

import java.util.List;

/**
 * Security Configuration for IAM Service
 *
 * <p>Architecture: - Stateless session management (JWT-based) - OAuth2 Resource Server support for
 * Keycloak integration (RS256 tokens validated via JWKS) - Method-level security with {@code
 *
 * @PreAuthorize} and {@code @PostAuthorize}
 *
 * <p>Authentication is Keycloak-only. All bearer tokens are validated against Keycloak's public
 * keys (JWKS endpoint) through the configured JwtDecoder. No local/custom JWT minting or
 * legacy password-based authentication is performed here.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    /**
     * CORS Configuration Source Allows requests from frontend applications
     *
     * <p>Allowed Origins: - <a href="http://localhost:3000">http://localhost:3000</a> (React dev server) - <a href="http://localhost:8080">http://localhost:8080</a> (Angular
     * dev server)
     *
     * <p>Allowed Methods: GET, POST, PUT, DELETE, OPTIONS Credentials: Allowed
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(
                List.of("http://localhost:3000", "http://localhost:3003", "http://localhost:8080"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Security Filter Chain Configuration
     *
     * <p>KEYCLOAK ONLY: - CORS enabled - CSRF disabled (stateless API, no session) - Stateless
     * session management - Exception handling (401/403 errors) - OAuth2 Resource Server (Keycloak
     * JWT validation via JWKS) - Public endpoints: auth, oauth2, actuator, swagger - All other
     * endpoints require a valid Keycloak JWT
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(
                        exception ->
                                exception
                                        .authenticationEntryPoint(
                                                (_, response, _) -> response.sendError(HttpStatus.UNAUTHORIZED.value(), "Unauthorized"))
                                        .accessDeniedHandler(
                                                (_, response, _) -> response.sendError(HttpStatus.FORBIDDEN.value(), "Forbidden")))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .authorizeHttpRequests(
                        (authz) ->
                                authz
                                        .requestMatchers(PublicUrlMatchers.all())
                                        .permitAll()
                                        .anyRequest()
                                        .authenticated());

        return http.build();
    }
}
