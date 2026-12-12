package com.nexus.core.utils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the rule that {@link RestService} never invents its own error: when the downstream service
 * answers 4xx/5xx, the exact status and body must reach the caller.
 *
 * <p>Masking the downstream status as a local 500 makes the caller (and the trace) blame the wrong
 * service, which is the whole point of correlation.
 */
class RestServiceErrorPropagationTest {

    private HttpServer server;
    private RestService restService;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(
                "/conflict",
                exchange -> respond(exchange, 409, "{\"message\":\"already exists\"}"));
        server.createContext(
                "/unavailable", exchange -> respond(exchange, 503, "downstream is down"));
        server.createContext(
                "/teapot-ish", exchange -> respond(exchange, 599, "non-standard status"));
        server.start();

        restService = new RestService(RestClient.create(), new WebConstants());
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsDownstream4xxStatusAndBody() {
        ResponseEntity<String> response =
                restService.coreRestCall(
                        url("/conflict"), null, null, HttpMethod.GET, 1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).contains("already exists");
    }

    @Test
    void forwardsDownstream5xxStatusAndBody() {
        ResponseEntity<String> response =
                restService.coreRestCall(
                        url("/unavailable"), null, null, HttpMethod.GET, 1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isEqualTo("downstream is down");
    }

    @Test
    void forwardsNonStandardErrorStatusInsteadOfCollapsingTo500() {
        ResponseEntity<String> response =
                restService.coreRestCall(
                        url("/teapot-ish"), null, null, HttpMethod.GET, 1L);

        assertThat(response.getStatusCode().value()).isEqualTo(599);
        assertThat(response.getBody()).isEqualTo("non-standard status");
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
        // Drain the request so the connection is reusable.
        exchange.getRequestBody().readAllBytes();
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private String url(String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }
}
