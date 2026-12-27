package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.NexusBuddyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/nexusbuddy")
@RequiredArgsConstructor
@Slf4j
public class NexusBuddyController {

    private final NexusBuddyService nexusBuddyService;

    // ============================================
    // Chat APIs (Proxy to NexusBuddy service)
    // ============================================
    @PostMapping("/api/chat")
    public ResponseEntity<String> chat(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying chat request to NexusBuddy");
        return nexusBuddyService.chat(payload, authToken);
    }

    @PostMapping("/api/chat/conversation")
    public ResponseEntity<String> chatWithConversation(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying chat conversation request to NexusBuddy");
        return nexusBuddyService.chatWithConversation(payload, authToken);
    }

    @PostMapping("/api/chat/direct")
    public ResponseEntity<String> directChat(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying direct chat request to NexusBuddy");
        return nexusBuddyService.directChat(payload, authToken);
    }

    @PostMapping(value = "/api/chat/stream", produces = "text/event-stream")
    public ResponseEntity<String> streamChat(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying streaming chat request to NexusBuddy");
        return nexusBuddyService.streamChat(payload, authToken);
    }

    @GetMapping("/api/chat/health")
    public ResponseEntity<String> health(@RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying health check to NexusBuddy");
        return nexusBuddyService.health(authToken);
    }

    // ============================================
    // Domain-based Chat APIs
    // ============================================
    @PostMapping(value = "/api/chat/stream/by-domain", produces = "text/event-stream")
    public ResponseEntity<String> streamChatByDomain(
            @RequestParam String domain,
            @RequestBody String payload,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying streaming chat request to NexusBuddy for domain: {}", domain);
        return nexusBuddyService.streamChatByDomain(payload, domain, authToken);
    }

    @PostMapping("/api/chat/by-domain")
    public ResponseEntity<String> chatByDomain(
            @RequestParam String domain,
            @RequestBody String payload,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying chat request to NexusBuddy for domain: {}", domain);
        return nexusBuddyService.chatByDomain(payload, domain, authToken);
    }

    // ============================================
    // Test/Debug Streaming Endpoint
    // ============================================
    @PostMapping(value = "/api/chat/stream/test", produces = "text/event-stream")
    public ResponseEntity<String> streamTestLogs(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying test streaming request to NexusBuddy");
        return nexusBuddyService.streamTestLogs(payload, authToken);
    }

    // ============================================
    // Client Config APIs (Admin)
    // ============================================
    @PostMapping("/admin/client-configs")
    public ResponseEntity<String> createClientConfig(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Creating client config");
        return nexusBuddyService.createClientConfig(payload, authToken);
    }

    @GetMapping("/admin/client-configs/{clientConfigId}")
    public ResponseEntity<String> getClientConfigById(
            @PathVariable Long clientConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching client config: {}", clientConfigId);
        return nexusBuddyService.getClientConfigById(clientConfigId, authToken);
    }

    @GetMapping("/admin/client-configs")
    public ResponseEntity<String> getAllClientConfigs(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching all client configs");
        return nexusBuddyService.getAllClientConfigs(authToken);
    }

    @GetMapping("/admin/client-configs/active")
    public ResponseEntity<String> getActiveClientConfigs(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching active client configs");
        return nexusBuddyService.getActiveClientConfigs(authToken);
    }

    @PutMapping("/admin/client-configs/{clientConfigId}")
    public ResponseEntity<String> updateClientConfig(
            @RequestBody String payload,
            @PathVariable Long clientConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Updating client config: {}", clientConfigId);
        return nexusBuddyService.updateClientConfig(clientConfigId, payload, authToken);
    }

    @DeleteMapping("/admin/client-configs/{clientConfigId}")
    public ResponseEntity<String> deactivateClientConfig(
            @PathVariable Long clientConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Deactivating client config: {}", clientConfigId);
        return nexusBuddyService.deactivateClientConfig(clientConfigId, authToken);
    }

    @GetMapping("/admin/client-configs/by-domain")
    public ResponseEntity<String> getClientConfigsByDomain(
            @RequestParam String domain, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching client configs by domain: {}", domain);
        return nexusBuddyService.getClientConfigsByDomain(domain, authToken);
    }

    // ============================================
    // Tools Config APIs (Admin)
    // ============================================
    @PostMapping("/admin/tools-configs")
    public ResponseEntity<String> createToolsConfig(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Creating tools config");
        return nexusBuddyService.createToolsConfig(payload, authToken);
    }

    @GetMapping("/admin/tools-configs/{toolsConfigId}")
    public ResponseEntity<String> getToolsConfigById(
            @PathVariable Long toolsConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching tools config: {}", toolsConfigId);
        return nexusBuddyService.getToolsConfigById(toolsConfigId, authToken);
    }

    @GetMapping("/admin/tools-configs")
    public ResponseEntity<String> getAllToolsConfigs(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching all tools configs");
        return nexusBuddyService.getAllToolsConfigs(authToken);
    }

    @GetMapping("/admin/tools-configs/active")
    public ResponseEntity<String> getActiveToolsConfigs(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching active tools configs");
        return nexusBuddyService.getActiveToolsConfigs(authToken);
    }

    @GetMapping("/admin/tools-configs/client/{clientConfigId}")
    public ResponseEntity<String> getToolsConfigsByClientConfigId(
            @PathVariable Long clientConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching tools configs for client: {}", clientConfigId);
        return nexusBuddyService.getToolsConfigsByClientConfigId(clientConfigId, authToken);
    }

    @PutMapping("/admin/tools-configs/{toolsConfigId}")
    public ResponseEntity<String> updateToolsConfig(
            @RequestBody String payload,
            @PathVariable Long toolsConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Updating tools config: {}", toolsConfigId);
        return nexusBuddyService.updateToolsConfig(toolsConfigId, payload, authToken);
    }

    @DeleteMapping("/admin/tools-configs/{toolsConfigId}")
    public ResponseEntity<String> deactivateToolsConfig(
            @PathVariable Long toolsConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Deactivating tools config: {}", toolsConfigId);
        return nexusBuddyService.deactivateToolsConfig(toolsConfigId, authToken);
    }

    // ============================================
    // Tools Param Config APIs (Admin)
    // ============================================
    @PostMapping("/admin/tools-param-configs")
    public ResponseEntity<String> createToolsParamConfig(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Creating tools param config");
        return nexusBuddyService.createToolsParamConfig(payload, authToken);
    }

    @GetMapping("/admin/tools-param-configs/{toolsParamConfigId}")
    public ResponseEntity<String> getToolsParamConfigById(
            @PathVariable Long toolsParamConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching tools param config: {}", toolsParamConfigId);
        return nexusBuddyService.getToolsParamConfigById(toolsParamConfigId, authToken);
    }

    @GetMapping("/admin/tools-param-configs")
    public ResponseEntity<String> getAllToolsParamConfigs(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching all tools param configs");
        return nexusBuddyService.getAllToolsParamConfigs(authToken);
    }

    @GetMapping("/admin/tools-param-configs/active")
    public ResponseEntity<String> getActiveToolsParamConfigs(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching active tools param configs");
        return nexusBuddyService.getActiveToolsParamConfigs(authToken);
    }

    @GetMapping("/admin/tools-param-configs/tool/{toolsConfigId}")
    public ResponseEntity<String> getToolsParamConfigsByToolsConfigId(
            @PathVariable Long toolsConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching tools param configs for tool: {}", toolsConfigId);
        return nexusBuddyService.getToolsParamConfigsByToolsConfigId(toolsConfigId, authToken);
    }

    @PutMapping("/admin/tools-param-configs/{toolsParamConfigId}")
    public ResponseEntity<String> updateToolsParamConfig(
            @RequestBody String payload,
            @PathVariable Long toolsParamConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Updating tools param config: {}", toolsParamConfigId);
        return nexusBuddyService.updateToolsParamConfig(toolsParamConfigId, payload, authToken);
    }

    @DeleteMapping("/admin/tools-param-configs/{toolsParamConfigId}")
    public ResponseEntity<String> deactivateToolsParamConfig(
            @PathVariable Long toolsParamConfigId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Deactivating tools param config: {}", toolsParamConfigId);
        return nexusBuddyService.deactivateToolsParamConfig(toolsParamConfigId, authToken);
    }

    // ============================================
    // Dashboard Analytics APIs
    // ============================================
    @GetMapping("/admin/dashboard/summary")
    public ResponseEntity<String> getDashboardSummary(
            @RequestParam(required = false) List<Long> clientIds,
            @RequestParam(defaultValue = "24h") String range,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching dashboard summary for range: {}, clientIds: {}", range, clientIds);
        return nexusBuddyService.getDashboardSummary(range, start, end, clientIds, authToken);
    }

    @GetMapping("/admin/dashboard/client-health")
    public ResponseEntity<String> getClientHealth(
            @RequestParam(required = false) List<Long> clientIds,
            @RequestParam(defaultValue = "24h") String range,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching client health for range: {}, clientIds: {}", range, clientIds);
        return nexusBuddyService.getClientHealth(range, start, end, clientIds, authToken);
    }

    @GetMapping("/admin/dashboard/requests/trends")
    public ResponseEntity<String> getRequestTrends(
            @RequestParam(required = false) List<Long> clientIds,
            @RequestParam(defaultValue = "24h") String range,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching request trends for range: {}, clientIds: {}", range, clientIds);
        return nexusBuddyService.getRequestTrends(range, start, end, clientIds, authToken);
    }

    @GetMapping("/admin/dashboard/tools/usage")
    public ResponseEntity<String> getToolUsage(
            @RequestParam(required = false) List<Long> clientIds,
            @RequestParam(defaultValue = "24h") String range,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching tool usage for range: {}, clientIds: {}", range, clientIds);
        return nexusBuddyService.getToolUsage(range, start, end, clientIds, authToken);
    }

    @GetMapping("/admin/dashboard/performance")
    public ResponseEntity<String> getPerformance(
            @RequestParam(required = false) List<Long> clientIds,
            @RequestParam(defaultValue = "24h") String range,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching performance metrics for range: {}, clientIds: {}", range, clientIds);
        return nexusBuddyService.getPerformance(range, start, end, clientIds, authToken);
    }

    @GetMapping("/admin/dashboard/config-insights")
    public ResponseEntity<String> getConfigInsights(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching configuration insights");
        return nexusBuddyService.getConfigInsights(authToken);
    }

    // ============================================
    // Seeder APIs
    // ============================================
    @PostMapping("/admin/seeder/nexus-core-ai-tools")
    public ResponseEntity<String> seedNexusCoreAiTools(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying seed request to NexusBuddy");
        return nexusBuddyService.seedNexusCoreAiTools(authToken);
    }

    @GetMapping("/admin/seeder/nexus-core-ai-tools/status")
    public ResponseEntity<String> getSeedStatus(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Proxying seed status request to NexusBuddy");
        return nexusBuddyService.getSeedStatus(authToken);
    }

    // ============================================
    // Conversation History APIs
    // ============================================
    @GetMapping("/api/conversations")
    public ResponseEntity<String> getConversations(
            @RequestParam String userId, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching conversations for user: {}", userId);
        return nexusBuddyService.getConversations(userId, authToken);
    }

    @GetMapping("/api/conversations/{id}")
    public ResponseEntity<String> getConversation(
            @RequestParam String userId,
            @PathVariable Long id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching conversation: {} for user: {}", id, userId);
        return nexusBuddyService.getConversation(id, userId, authToken);
    }

    @PostMapping("/api/conversations")
    public ResponseEntity<String> createConversation(
            @RequestBody String payload, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Creating conversation");
        return nexusBuddyService.createConversation(payload, authToken);
    }

    @PutMapping("/api/conversations/{id}")
    public ResponseEntity<String> updateConversation(
            @RequestBody String payload,
            @PathVariable Long id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Updating conversation: {}", id);
        return nexusBuddyService.updateConversation(id, payload, authToken);
    }

    @DeleteMapping("/api/conversations/{id}")
    public ResponseEntity<String> deleteConversation(
            @RequestParam String userId,
            @PathVariable Long id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Deleting conversation: {} for user: {}", id, userId);
        return nexusBuddyService.deleteConversation(id, userId, authToken);
    }

    // ============================================
    // Client Insights APIs
    // ============================================
    @GetMapping("/admin/client-insights/{clientId}")
    public ResponseEntity<String> getClientInsights(
            @RequestParam(required = false) String end,
            @PathVariable Long clientId,
            @RequestParam(defaultValue = "24h") String range,
            @RequestParam(required = false) String start,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info("Fetching client insights for clientId: {}, range: {}", clientId, range);
        return nexusBuddyService.getClientInsights(clientId, range, start, end, authToken);
    }

    @GetMapping("/admin/client-insights/{clientId}/tools")
    public ResponseEntity<String> getClientToolInsights(
            @RequestParam(required = false) String sort,
            @PathVariable Long clientId,
            @RequestParam(defaultValue = "24h") String range,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageOffset,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info(
                "Fetching client tool insights for clientId: {}, range: {}, page: {}, size: {}",
                clientId,
                range,
                pageNo,
                pageOffset);
        return nexusBuddyService.getClientToolInsights(
                clientId, range, start, end, pageNo, pageOffset, sort, authToken);
    }

    @GetMapping("/admin/client-insights/{clientId}/logs")
    public ResponseEntity<String> getClientLogs(
            @RequestParam(required = false) String sort,
            @PathVariable Long clientId,
            @RequestParam(required = false) String toolName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String statusCode,
            @RequestParam(required = false) String httpMethod,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageOffset,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        log.info(
                "Fetching client logs for clientId: {}, toolName: {}, status: {}, statusCode: {}, httpMethod: {}, startDate: {}, endDate: {}, page: {}, size: {}",
                clientId,
                toolName,
                status,
                statusCode,
                httpMethod,
                startDate,
                endDate,
                pageNo,
                pageOffset);
        return nexusBuddyService.getClientLogs(
                clientId,
                toolName,
                status,
                statusCode,
                httpMethod,
                startDate,
                endDate,
                pageNo,
                pageOffset,
                sort,
                authToken);
    }
}
