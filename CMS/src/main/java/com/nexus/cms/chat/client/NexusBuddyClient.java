package com.nexus.cms.chat.client;

import com.nexus.cms.chat.model.BotAskRequest;
import com.nexus.cms.chat.model.BotAskResponse;
import com.nexus.cms.config.HttpClients;
import com.nexus.cms.security.ServiceTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Calls NexusBuddy's internal chat endpoint as the platform's service account.
 *
 * <p>No user token is forwarded: NexusBuddy must never act with the asker's authority. It receives
 * a scope (organisation id and type) that CMS already validated, and can only read that scope.
 */
@Component
@Slf4j
public class NexusBuddyClient {

    private final RestClient restClient;
    private final String chatUrl;
    private final ServiceTokenProvider tokenProvider;

    public NexusBuddyClient(
            @Value("${nexusbuddy.endpoint.url:http://localhost:8087}") String baseUrl,
            ServiceTokenProvider tokenProvider,
            HttpClients httpClients) {
        this.tokenProvider = tokenProvider;
        this.chatUrl = stripTrailingSlash(baseUrl) + "/nexusbuddy/api/internal/chat";
        this.restClient = httpClients.builder()
                .baseUrl(stripTrailingSlash(baseUrl))
                .build();
    }

    /**
     * Ask the assistant a question within an organisation's scope.
     *
     * @throws IllegalStateException when NexusBuddy is unreachable or rejects the call
     */
    public BotAskResponse ask(BotAskRequest request) {
        return restClient.post()
                .uri(chatUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProvider.getToken())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(BotAskResponse.class);
    }

    private static String stripTrailingSlash(String url) {
        return url != null && url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
