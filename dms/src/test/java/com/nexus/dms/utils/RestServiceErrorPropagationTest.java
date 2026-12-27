package com.nexus.dms.utils;

import com.nexus.dms.entities.DmsLogs;
import com.nexus.dms.repository.DmsLogsRepo;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the rule that {@code dmsRestCall} forwards the downstream status instead of inventing a
 * local 500. The audit log write runs in {@code finally}, so the repo is mocked.
 */
class RestServiceErrorPropagationTest {

    private HttpServer server;
    private DmsLogsRepo dmsLogsRepo;
    private CommonUtils commonUtils;
    private RestService restService;

    @BeforeEach
    void setUp() throws IOException {
        dmsLogsRepo = Mockito.mock(DmsLogsRepo.class);
        commonUtils = Mockito.mock(CommonUtils.class);
        Mockito.when(commonUtils.jsonValidator(Mockito.anyString())).thenReturn("{}");

        restService = new RestService(dmsLogsRepo, commonUtils, RestClient.create());

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/not-found", exchange -> respond(exchange, 404, "{\"message\":\"missing\"}"));
        server.createContext("/unavailable", exchange -> respond(exchange, 503, "downstream is down"));
        server.createContext("/non-standard", exchange -> respond(exchange, 599, "non-standard status"));
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsDownstream4xxStatusAndBody() {
        ResponseEntity<?> response =
                restService.dmsRestCall(url("/not-found"), null, null, HttpMethod.GET, 7L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("{\"message\":\"missing\"}");
        Mockito.verify(dmsLogsRepo).save(Mockito.any(DmsLogs.class));
    }

    @Test
    void forwardsDownstream5xxStatusAndBody() {
        ResponseEntity<?> response =
                restService.dmsRestCall(url("/unavailable"), null, null, HttpMethod.GET, 7L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isEqualTo("downstream is down");
    }

    @Test
    void forwardsNonStandardErrorStatusInsteadOfCollapsingTo500() {
        ResponseEntity<?> response =
                restService.dmsRestCall(url("/non-standard"), null, null, HttpMethod.GET, 7L);

        assertThat(response.getStatusCode().value()).isEqualTo(599);
        assertThat(response.getBody()).isEqualTo("non-standard status");
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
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
