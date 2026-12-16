package com.nexus.iam.config;

import com.nexus.iam.dto.ErrorResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Configures message converters so that {@link ErrorResponseDto} can be serialized
 * even when the original request content type is {@code text/plain} (e.g. Prometheus
 * scrape endpoints). Without this, a client abort on a text/plain endpoint causes
 * {@code HttpMessageNotWritableException} because no converter supports
 * {@code ErrorResponseDto} + {@code text/plain}.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Ensure a StringHttpMessageConverter exists for text/plain responses.
        boolean hasStringConverter = converters.stream()
                .anyMatch(c -> c instanceof StringHttpMessageConverter);
        if (!hasStringConverter) {
            converters.add(new StringHttpMessageConverter(StandardCharsets.UTF_8));
        }

        // Ensure MappingJackson2HttpMessageConverter supports text/plain so that
        // ErrorResponseDto can be written even when the request accepted text/plain.
        converters.stream()
                .filter(MappingJackson2HttpMessageConverter.class::isInstance)
                .map(MappingJackson2HttpMessageConverter.class::cast)
                .findFirst()
                .ifPresent(converter -> converter.setSupportedMediaTypes(
                        List.of(
                                MediaType.APPLICATION_JSON,
                                new MediaType("application", "json", StandardCharsets.UTF_8),
                                MediaType.TEXT_PLAIN,
                                new MediaType("text", "plain", StandardCharsets.UTF_8)
                        )
                ));
    }
}
