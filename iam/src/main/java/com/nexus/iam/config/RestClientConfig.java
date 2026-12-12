package com.nexus.iam.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Configuration for the shared {@link RestClient} bean with timeout settings and robust message
 * converters. {@code RestClient} is the modern replacement for {@code RestTemplate} in Spring
 * Framework 6.1+.
 *
 * <p>The client is explicitly configured with {@link StringHttpMessageConverter} and
 * {@link MappingJackson2HttpMessageConverter} to handle all common response content types
 * (text/plain, application/json, etc.) without "no suitable HttpMessageConverter" errors.
 */
@Configuration
public class RestClientConfig {

    /**
     * Create a {@link RestClient} with buffering support (for timeout/retry) and explicit message
     * converters to handle text/plain, application/json, and other common content types.
     */
    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(30000);

        ClientHttpRequestFactory bufferingFactory = new BufferingClientHttpRequestFactory(factory);

        // Explicitly set message converters to ensure String and JSON are always supported.
        // StringHttpMessageConverter handles text/plain, text/html, etc.
        // MappingJackson2HttpMessageConverter handles application/json.
        // FormHttpMessageConverter handles application/x-www-form-urlencoded (required for
        // Keycloak Direct Access Grant / token endpoint requests that send MultiValueMap bodies).
        FormHttpMessageConverter formConverter = new FormHttpMessageConverter();

        StringHttpMessageConverter stringConverter =
                new StringHttpMessageConverter(StandardCharsets.UTF_8);
        stringConverter.setSupportedMediaTypes(
                List.of(
                        org.springframework.http.MediaType.TEXT_PLAIN,
                        org.springframework.http.MediaType.TEXT_HTML,
                        org.springframework.http.MediaType.APPLICATION_JSON,
                        org.springframework.http.MediaType.APPLICATION_XML,
                        org.springframework.http.MediaType.ALL));

        MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();

        // RestTemplate used URI_COMPONENT encoding for backwards compatibility. Keep the same
        // behaviour so URLs that are already encoded are not double-encoded.
        DefaultUriBuilderFactory uriBuilderFactory = new DefaultUriBuilderFactory();
        uriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.URI_COMPONENT);

        // Start from Boot's auto-configured builder: it carries the observation (tracing)
        // customizers. A plain RestClient.builder() would silently drop them.
        return builder
                .uriBuilderFactory(uriBuilderFactory)
                .requestFactory(bufferingFactory)
                .configureMessageConverters(
                        converters ->
                                converters
                                        .addCustomConverter(formConverter)
                                        .addCustomConverter(stringConverter)
                                        .addCustomConverter(jsonConverter))
                .build();
    }
}
