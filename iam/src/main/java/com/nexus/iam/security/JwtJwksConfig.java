package com.nexus.iam.security;

import com.nexus.iam.config.HttpClients;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.Resource;
import com.nimbusds.jose.util.ResourceRetriever;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

/**
 * Configuration for JWT and JWKS (JSON Web Key Set) handling.
 *
 * <p>This configuration provides:
 *
 * <ol>
 *   <li>A dedicated {@link RestClient} with extended timeouts for the JWKS endpoint
 *   <li>A {@link JwtDecoder} that fetches and caches keys from Keycloak
 *   <li>Proper error handling and logging for JWT validation
 * </ol>
 *
 * <p>Issue: Spring Security OAuth2 JWT decoder times out when fetching JWKS from Keycloak. Cause:
 * default timeouts are too short for slow Keycloak instances. Solution: use a dedicated RestClient
 * with a 60s read timeout and Nimbus caching.
 */
@Configuration
@Slf4j
public class JwtJwksConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    @Value("${keycloak.jwt.connection-timeout:15000}")
    private int connectionTimeout;

    @Value("${keycloak.jwt.read-timeout:60000}")
    private int readTimeout;

    private final HttpClients httpClients;

    public JwtJwksConfig(HttpClients httpClients) {
        this.httpClients = httpClients;
    }

    /**
     * Creates a JwtDecoder bean with proper timeout configuration. Uses a RestClient-backed JWKS
     * resource retriever to fetch public keys from Keycloak.
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        log.info("Initializing JwtDecoder with JWKS URI: {}", jwkSetUri);

        RestClient jwksRestClient = createJwksRestClient();

        URL jwkSetUrl;
        try {
            jwkSetUrl = URI.create(jwkSetUri).toURL();
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid JWKS URI: " + jwkSetUri, e);
        }

        JWKSource<SecurityContext> jwkSource =
                JWKSourceBuilder.<SecurityContext>create(
                                jwkSetUrl, new RestClientResourceRetriever(jwksRestClient))
                        .refreshAheadCache(false)
                        .rateLimited(false)
                        .cache(true)
                        .build();

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSource(jwkSource).build();

        log.info("JwtDecoder initialized successfully");
        return decoder;
    }

    /**
     * Creates a RestClient specifically for JWKS endpoint requests with increased timeouts to
     * prevent "Read timed out" errors.
     *
     * <p>Configuration:
     *
     * <ul>
     *   <li>Connection Timeout: 15 seconds (connect to Keycloak)
     *   <li>Read Timeout: 60 seconds (wait for JWKS response)
     * </ul>
     */
    private RestClient createJwksRestClient() {
        log.info(
                "Creating JWKS RestClient with connectionTimeout={}ms, readTimeout={}ms",
                connectionTimeout,
                readTimeout);

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectionTimeout);
        factory.setReadTimeout(readTimeout);

        // Boot's builder so the observation (tracing) customizers apply to JWKS fetches.
        return httpClients.builder()
                .requestFactory(new BufferingClientHttpRequestFactory(factory))
                .build();
    }

    /**
     * Retrieves the JWKS document over the dedicated RestClient.
     */
    private static final class RestClientResourceRetriever implements ResourceRetriever {

        private static final MediaType JWK_SET_JSON =
                MediaType.parseMediaType("application/jwk-set+json");

        private final RestClient restClient;

        private RestClientResourceRetriever(RestClient restClient) {
            this.restClient = restClient;
        }

        @Override
        public Resource retrieveResource(URL url) throws IOException {
            try {
                ResponseEntity<String> response =
                        restClient
                                .get()
                                .uri(url.toURI())
                                .accept(MediaType.APPLICATION_JSON, JWK_SET_JSON)
                                .retrieve()
                                .toEntity(String.class);

                MediaType contentType = response.getHeaders().getContentType();
                return new Resource(
                        response.getBody() != null ? response.getBody() : "",
                        contentType != null ? contentType.toString() : null);
            } catch (RestClientException | URISyntaxException e) {
                throw new IOException("Could not retrieve JWKS from " + url, e);
            }
        }
    }
}
