package com.nexus.nexusbuddy.util;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the rule that {@code nexusBuddyCall} forwards the downstream status instead of collapsing
 * every error into a local 500.
 *
 * <p>Before, the WebClient handlers wrapped errors in a {@link RuntimeException}, which the catch-all
 * turned into a 500 and the caller lost both the status and the body.
 */
class RestServicesErrorPropagationTest {

    private HttpServer server;
    private RestServices restServices;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/reject", exchange -> respond(exchange, 422, "{\"message\":\"invalid tool call\"}"));
        server.createContext("/unavailable", exchange -> respond(exchange, 503, "downstream is down"));
        server.start();

        // A null Logger skips the audit-log write; this test only cares about propagation.
        restServices =
                new RestServices(
                        "http://127.0.0.1:" + server.getAddress().getPort(),
                        Duration.ofSeconds(10),
                        Map.of(),
                        null);
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsDownstream4xxStatusAndBody() {
        ResponseEntity<?> response = call("/reject");

        assertThat(response.getStatusCode().value()).isEqualTo(422);
        assertThat(response.getBody()).isEqualTo("{\"message\":\"invalid tool call\"}");
    }

    @Test
    void forwardsDownstream5xxStatusAndBody() {
        ResponseEntity<?> response = call("/unavailable");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isEqualTo("downstream is down");
    }

    private ResponseEntity<?> call(String path) {
        return restServices.nexusBuddyCall(
                "http://127.0.0.1:" + server.getAddress().getPort() + path,
                Map.of("toolName", "demo"),
                null,
                HttpMethod.POST,
                null,
                "demo");
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
        exchange.getRequestBody().readAllBytes();
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
