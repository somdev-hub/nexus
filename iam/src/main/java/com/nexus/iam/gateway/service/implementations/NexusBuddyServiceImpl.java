package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.NexusBuddyService;
import com.nexus.iam.properties.NexusBuddyWebConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NexusBuddyServiceImpl implements NexusBuddyService {
    private final RestService restService;
    private final WebConstants webConstants;
    private final NexusBuddyWebConstants nexusBuddy;
    private final CommonUtils commonUtils;

    // ============================================
    // Chat APIs (Proxy to NexusBuddy service)
    // ============================================
    @Override
    public ResponseEntity<String> chat(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat()).toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> chatWithConversation(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat())
                        .pathSegment("conversation")
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> directChat(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat())
                        .pathSegment("direct")
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put("Content-Type", "text/plain");
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> streamChat(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat())
                        .pathSegment("stream")
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> health(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat())
                        .pathSegment("health")
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    // ============================================
    // Domain-based Chat APIs
    // ============================================
    @Override
    public ResponseEntity<String> streamChatByDomain(
            String payload, String domain, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat())
                        .pathSegment("stream", "by-domain")
                        .queryParam("domain", domain)
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> chatByDomain(String payload, String domain, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat())
                        .pathSegment("by-domain")
                        .queryParam("domain", domain)
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    // ============================================
    // Test/Debug Streaming Endpoint
    // ============================================
    @Override
    public ResponseEntity<String> streamTestLogs(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiChat())
                        .pathSegment("stream", "test")
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    // ============================================
    // Client Config APIs
    // ============================================
    @Override
    public ResponseEntity<String> createClientConfig(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientConfigs())
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> getClientConfigById(Long clientConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientConfigs())
                        .pathSegment(clientConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getAllClientConfigs(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientConfigs())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getActiveClientConfigs(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientConfigs())
                        .pathSegment("active")
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> updateClientConfig(
            Long clientConfigId, String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientConfigs())
                        .pathSegment(clientConfigId.toString())
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<String> deactivateClientConfig(Long clientConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientConfigs())
                        .pathSegment(clientConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<String> getClientConfigsByDomain(String domain, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientConfigs())
                        .pathSegment("by-domain")
                        .queryParam("domain", domain)
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    // ============================================
    // Tools Config APIs
    // ============================================
    @Override
    public ResponseEntity<String> createToolsConfig(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsConfigs())
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> getToolsConfigById(Long toolsConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsConfigs())
                        .pathSegment(toolsConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getAllToolsConfigs(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsConfigs())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getActiveToolsConfigs(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsConfigs())
                        .pathSegment("active")
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getToolsConfigsByClientConfigId(
            Long clientConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsConfigs())
                        .pathSegment("client", clientConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> updateToolsConfig(
            Long toolsConfigId, String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsConfigs())
                        .pathSegment(toolsConfigId.toString())
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<String> deactivateToolsConfig(Long toolsConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsConfigs())
                        .pathSegment(toolsConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, null);
    }

    // ============================================
    // Tools Param Config APIs
    // ============================================
    @Override
    public ResponseEntity<String> createToolsParamConfig(String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsParamConfigs())
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> getToolsParamConfigById(Long toolsParamConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsParamConfigs())
                        .pathSegment(toolsParamConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getAllToolsParamConfigs(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsParamConfigs())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getActiveToolsParamConfigs(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsParamConfigs())
                        .pathSegment("active")
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getToolsParamConfigsByToolsConfigId(
            Long toolsConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsParamConfigs())
                        .pathSegment("tool", toolsConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> updateToolsParamConfig(
            Long toolsParamConfigId, String payload, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsParamConfigs())
                        .pathSegment(toolsParamConfigId.toString())
                        .toUriString();
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<String> deactivateToolsParamConfig(
            Long toolsParamConfigId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminToolsParamConfigs())
                        .pathSegment(toolsParamConfigId.toString())
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, null);
    }

    // ============================================
    // Dashboard Analytics APIs
    // ============================================
    @Override
    public ResponseEntity<String> getDashboardSummary(
            String range, String start, String end, List<Long> clientIds, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminDashboard())
                        .pathSegment("summary")
                        .queryParam("range", range);
        if (start != null) builder.queryParam("start", start);
        if (end != null) builder.queryParam("end", end);
        if (clientIds != null && !clientIds.isEmpty()) {
            for (Long id : clientIds) {
                builder.queryParam("clientIds", id);
            }
        }
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getClientHealth(
            String range, String start, String end, List<Long> clientIds, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminDashboard())
                        .pathSegment("client-health")
                        .queryParam("range", range);
        if (start != null) builder.queryParam("start", start);
        if (end != null) builder.queryParam("end", end);
        if (clientIds != null && !clientIds.isEmpty()) {
            for (Long id : clientIds) {
                builder.queryParam("clientIds", id);
            }
        }
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getRequestTrends(
            String range, String start, String end, List<Long> clientIds, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminDashboard())
                        .pathSegment("requests", "trends")
                        .queryParam("range", range);
        if (start != null) builder.queryParam("start", start);
        if (end != null) builder.queryParam("end", end);
        if (clientIds != null && !clientIds.isEmpty()) {
            for (Long id : clientIds) {
                builder.queryParam("clientIds", id);
            }
        }
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getToolUsage(
            String range, String start, String end, List<Long> clientIds, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminDashboard())
                        .pathSegment("tools", "usage")
                        .queryParam("range", range);
        if (start != null) builder.queryParam("start", start);
        if (end != null) builder.queryParam("end", end);
        if (clientIds != null && !clientIds.isEmpty()) {
            for (Long id : clientIds) {
                builder.queryParam("clientIds", id);
            }
        }
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getPerformance(
            String range, String start, String end, List<Long> clientIds, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminDashboard())
                        .pathSegment("performance")
                        .queryParam("range", range);
        if (start != null) builder.queryParam("start", start);
        if (end != null) builder.queryParam("end", end);
        if (clientIds != null && !clientIds.isEmpty()) {
            for (Long id : clientIds) {
                builder.queryParam("clientIds", id);
            }
        }
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getConfigInsights(String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminDashboard())
                        .pathSegment("config-insights")
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    // ============================================
    // Client Insights APIs
    // ============================================
    @Override
    public ResponseEntity<String> getClientInsights(
            Long clientId, String range, String start, String end, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyAdminClientInsights())
                        .pathSegment(clientId.toString())
                        .queryParam("range", range);
        if (start != null) builder.queryParam("start", start);
        if (end != null) builder.queryParam("end", end);
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getClientToolInsights(
            Long clientId,
            String range,
            String start,
            String end,
            Integer pageNo,
            Integer pageOffset,
            String sort,
            String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(
                                        nexusBuddy.getNexusbuddyAdminClientInsightsByClientIdTools(),
                                        clientId.toString()))
                        .queryParam("range", range)
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset);
        if (start != null) builder.queryParam("start", start);
        if (end != null) builder.queryParam("end", end);
        if (sort != null) builder.queryParam("sort", sort);
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> seedNexusCoreAiTools(String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(
                nexusBuddy.getNexusbuddyAdminSeederNexusCoreAiTools(),
                null,
                headers,
                HttpMethod.POST,
                null);
    }

    @Override
    public ResponseEntity<String> getSeedStatus(String authToken) {
        return restService.iamRestCall(
                nexusBuddy.getNexusbuddyAdminSeederNexusCoreAiToolsStatus(),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.GET,
                null);
    }

    @Override
    public ResponseEntity<String> getConversations(String userId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(nexusBuddy.getNexusbuddyApiConversations())
                        .queryParam("userId", userId)
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> getConversation(Long id, String userId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(nexusBuddy.getNexusbuddyApiConversationsById(), id))
                        .queryParam("userId", userId)
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> createConversation(String payload, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(
                nexusBuddy.getNexusbuddyApiConversations(), payload, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<String> updateConversation(Long id, String payload, String authToken) {
        String url = CommonUtils.buildUrl(nexusBuddy.getNexusbuddyApiConversationsById(), id);
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        return restService.iamRestCall(url, payload, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<String> deleteConversation(Long id, String userId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(nexusBuddy.getNexusbuddyApiConversationsById(), id))
                        .queryParam("userId", userId)
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<String> getClientLogs(
            Long clientId,
            String toolName,
            String status,
            String statusCode,
            String httpMethod,
            String startDate,
            String endDate,
            Integer pageNo,
            Integer pageOffset,
            String sort,
            String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(
                                        nexusBuddy.getNexusbuddyAdminClientInsightsByClientIdLogs(),
                                        clientId.toString()))
                        .queryParam("pageNo", pageNo)
                        .queryParam("pageOffset", pageOffset);
        if (toolName != null) builder.queryParam("toolName", toolName);
        if (status != null) builder.queryParam("status", status);
        if (statusCode != null) builder.queryParam("statusCode", statusCode);
        if (httpMethod != null) builder.queryParam("httpMethod", httpMethod);
        if (startDate != null) builder.queryParam("startDate", startDate);
        if (endDate != null) builder.queryParam("endDate", endDate);
        if (sort != null) builder.queryParam("sort", sort);
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }
}
