package com.nexus.nexusbuddy.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Central factory for every outbound {@link RestClient} in this service.
 *
 * <p>Spring Boot only applies its {@code RestClientCustomizer}s - including the observation layer
 * that injects {@code traceparent} for distributed tracing - to builders obtained from the
 * auto-configured {@link RestClient.Builder} prototype bean. Clients created with
 * {@code RestClient.create()} or {@code RestClient.builder()} bypass those customizers, so every
 * call made through them runs outside the current trace.
 *
 * <p>Always obtain clients here instead of the static factories. This class and the shared
 * {@code RestClient} bean definition are the only two places allowed to build a client.
 */
@Component
public final class HttpClients {

    private final ObjectProvider<RestClient.Builder> builders;

    public HttpClients(ObjectProvider<RestClient.Builder> builders) {
        this.builders = builders;
    }

    /**
     * A Boot-configured builder, freshly obtained per call. The bean is prototype-scoped and
     * mutable, so it must never be cached in a field.
     */
    public RestClient.Builder builder() {
        return builders.getObject();
    }

    /** JSON, form and text calls. */
    public RestClient create() {
        return builder().build();
    }

    /**
     * Binary reads (attachments, downloads). {@link ByteArrayHttpMessageConverter} is registered
     * first so {@code byte[].class} responses win over the string converter, which claims
     * {@code MediaType.ALL} in the shared bean.
     */
    public RestClient createBinary() {
        return builder()
                .configureMessageConverters(
                        converters -> converters.addCustomConverter(new ByteArrayHttpMessageConverter()))
                .build();
    }
}
