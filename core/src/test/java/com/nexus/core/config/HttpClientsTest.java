package com.nexus.core.config;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.boot.restclient.autoconfigure.RestClientAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the rule that every outbound client is built from Boot's auto-configured {@link
 * RestClient.Builder}.
 *
 * <p>A test customizer stands in for {@code ObservationRestClientCustomizer} (the one that injects
 * {@code traceparent}): if {@link HttpClients} - or a future shortcut - went through
 * {@code RestClient.create()} or {@code RestClient.builder()}, the customizer would not run and the
 * captured header would be missing.
 */
class HttpClientsTest {

    private static final String CUSTOMIZER_HEADER = "X-From-Customizer";
    private static final byte[] BINARY_PAYLOAD = "attachment-bytes".getBytes(StandardCharsets.UTF_8);

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner()
                    .withConfiguration(
                            AutoConfigurations.of(RestClientAutoConfiguration.class))
                    .withBean(
                            "testCustomizer",
                            RestClientCustomizer.class,
                            () ->
                                    builder ->
                                            builder.defaultHeader(CUSTOMIZER_HEADER, "applied"))
                    .withBean(HttpClients.class);

    private final AtomicReference<String> seenCustomizerHeader = new AtomicReference<>();

    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(
                "/json",
                exchange -> {
                    seenCustomizerHeader.set(
                            exchange.getRequestHeaders().getFirst(CUSTOMIZER_HEADER));
                    respond(
                            exchange,
                            MediaType.APPLICATION_JSON_VALUE,
                            "{\"ok\":true}".getBytes(StandardCharsets.UTF_8));
                });
        server.createContext(
                "/bytes",
                exchange -> {
                    seenCustomizerHeader.set(
                            exchange.getRequestHeaders().getFirst(CUSTOMIZER_HEADER));
                    respond(exchange, MediaType.APPLICATION_OCTET_STREAM_VALUE, BINARY_PAYLOAD);
                });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void createAppliesBootCustomizers() {
        runner.run(
                context -> {
                    context.getBean(HttpClients.class)
                            .create()
                            .get()
                            .uri(url("/json"))
                            .retrieve()
                            .toBodilessEntity();

                    assertThat(seenCustomizerHeader.get()).isEqualTo("applied");
                });
    }

    @Test
    void createBinaryAlsoAppliesBootCustomizersAndReadsBytes() {
        runner.run(
                context -> {
                    byte[] body =
                            context.getBean(HttpClients.class)
                                    .createBinary()
                                    .get()
                                    .uri(url("/bytes"))
                                    .retrieve()
                                    .body(byte[].class);

                    assertThat(body).isEqualTo(BINARY_PAYLOAD);
                    assertThat(seenCustomizerHeader.get()).isEqualTo("applied");
                });
    }

    @Test
    void builderHandsOutAFreshPrototypeEachCall() {
        runner.run(
                context -> {
                    HttpClients clients = context.getBean(HttpClients.class);

                    // The Boot builder bean is prototype-scoped and mutable; caching it in a
                    // field would make one caller's customization leak into the next.
                    assertThat(clients.builder()).isNotSameAs(clients.builder());
                });
    }

    private void respond(HttpExchange exchange, String contentType, byte[] body)
            throws IOException {
        exchange.getResponseHeaders().add("Content-Type", contentType);
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    private String url(String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }
}
