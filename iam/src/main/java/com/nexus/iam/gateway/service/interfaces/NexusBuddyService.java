package com.nexus.iam.gateway.service.interfaces;

import org.springframework.http.ResponseEntity;

import java.util.List;

public interface NexusBuddyService {

    // ============================================
    // Chat APIs (Proxy to NexusBuddy service)
    // ============================================
    ResponseEntity<String> chat(String payload, String authToken);

    ResponseEntity<String> chatWithConversation(String payload, String authToken);

    ResponseEntity<String> directChat(String payload, String authToken);

    ResponseEntity<String> streamChat(String payload, String authToken);

    ResponseEntity<String> health(String authToken);

    // ============================================
    // Domain-based Chat APIs
    // ============================================
    ResponseEntity<String> streamChatByDomain(String payload, String domain, String authToken);

    ResponseEntity<String> chatByDomain(String payload, String domain, String authToken);

    // ============================================
    // Test/Debug Streaming Endpoint
    // ============================================
    ResponseEntity<String> streamTestLogs(String payload, String authToken);

    // ============================================
    // Client Config APIs
    // ============================================
    ResponseEntity<String> createClientConfig(String payload, String authToken);

    ResponseEntity<String> getClientConfigById(Long clientConfigId, String authToken);

    ResponseEntity<String> getAllClientConfigs(String authToken);

    ResponseEntity<String> getActiveClientConfigs(String authToken);

    ResponseEntity<String> updateClientConfig(Long clientConfigId, String payload, String authToken);

    ResponseEntity<String> deactivateClientConfig(Long clientConfigId, String authToken);

    ResponseEntity<String> getClientConfigsByDomain(String domain, String authToken);

    // ============================================
    // Tools Config APIs
    // ============================================
    ResponseEntity<String> createToolsConfig(String payload, String authToken);

    ResponseEntity<String> getToolsConfigById(Long toolsConfigId, String authToken);

    ResponseEntity<String> getAllToolsConfigs(String authToken);

    ResponseEntity<String> getActiveToolsConfigs(String authToken);

    ResponseEntity<String> getToolsConfigsByClientConfigId(Long clientConfigId, String authToken);

    ResponseEntity<String> updateToolsConfig(Long toolsConfigId, String payload, String authToken);

    ResponseEntity<String> deactivateToolsConfig(Long toolsConfigId, String authToken);

    // ============================================
    // Tools Param Config APIs
    // ============================================
    ResponseEntity<String> createToolsParamConfig(String payload, String authToken);

    ResponseEntity<String> getToolsParamConfigById(Long toolsParamConfigId, String authToken);

    ResponseEntity<String> getAllToolsParamConfigs(String authToken);

    ResponseEntity<String> getActiveToolsParamConfigs(String authToken);

    ResponseEntity<String> getToolsParamConfigsByToolsConfigId(Long toolsConfigId, String authToken);

    ResponseEntity<String> updateToolsParamConfig(
            Long toolsParamConfigId, String payload, String authToken);

    ResponseEntity<String> deactivateToolsParamConfig(Long toolsParamConfigId, String authToken);

    // ============================================
    // Dashboard Analytics APIs
    // ============================================
    ResponseEntity<String> getDashboardSummary(
            String range, String start, String end, List<Long> clientIds, String authToken);

    ResponseEntity<String> getClientHealth(
            String range, String start, String end, List<Long> clientIds, String authToken);

    ResponseEntity<String> getRequestTrends(
            String range, String start, String end, List<Long> clientIds, String authToken);

    ResponseEntity<String> getToolUsage(
            String range, String start, String end, List<Long> clientIds, String authToken);

    ResponseEntity<String> getPerformance(
            String range, String start, String end, List<Long> clientIds, String authToken);

    ResponseEntity<String> getConfigInsights(String authToken);

    // ============================================
    // Seeder APIs
    // ============================================
    ResponseEntity<String> seedNexusCoreAiTools(String authToken);

    ResponseEntity<String> getSeedStatus(String authToken);

    // ============================================
    // Conversation History APIs
    // ============================================
    ResponseEntity<String> getConversations(String userId, String authToken);

    ResponseEntity<String> getConversation(Long id, String userId, String authToken);

    ResponseEntity<String> createConversation(String payload, String authToken);

    ResponseEntity<String> updateConversation(Long id, String payload, String authToken);

    ResponseEntity<String> deleteConversation(Long id, String userId, String authToken);

    // ============================================
    // Client Insights APIs
    // ============================================
    ResponseEntity<String> getClientInsights(
            Long clientId, String range, String start, String end, String authToken);

    ResponseEntity<String> getClientToolInsights(
            Long clientId,
            String range,
            String start,
            String end,
            Integer pageNo,
            Integer pageOffset,
            String sort,
            String authToken);

    ResponseEntity<String> getClientLogs(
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
            String authToken);
}
