package com.nexus.nexusbuddy.service.implementations;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.nexusbuddy.model.entities.ClientConfig;
import com.nexus.nexusbuddy.model.entities.ToolsConfig;
import com.nexus.nexusbuddy.model.entities.ToolsParamConfig;
import com.nexus.nexusbuddy.model.enums.DataType;
import com.nexus.nexusbuddy.model.enums.ParamType;
import com.nexus.nexusbuddy.model.enums.ToolsHttpMethod;
import com.nexus.nexusbuddy.repository.ClientConfigRepository;
import com.nexus.nexusbuddy.repository.ToolsConfigRepository;
import com.nexus.nexusbuddy.repository.ToolsParamConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Seeds the tool catalogs that NexusBuddy uses against Nexus Core.
 *
 * <p>Two separate catalogs exist on purpose:
 * <ul>
 *   <li>{@code Nexus Core AI Tools} — the raw {@code /core/ai-tools/**} surface. It returns full
 *       pages and is meant for administrators exploring the API.</li>
 *   <li>{@code Nexus Chat Tools} — the compact {@code /core/chat-tools/**} surface used when the
 *       assistant answers inside a conversation. Chat answers may be shared with another
 *       organization, so these tools return display-ready summaries, not raw records.</li>
 * </ul>
 *
 * <p>Seeding is idempotent: existing clients are reused and existing tools are skipped.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NexusCoreAiToolsSeederService {

    private final ClientConfigRepository clientConfigRepository;
    private final ToolsConfigRepository toolsConfigRepository;
    private final ToolsParamConfigRepository toolsParamConfigRepository;
    private final ObjectMapper objectMapper;

    private static final String CORE_CLIENT_NAME = "Nexus Core AI Tools";
    private static final String CHAT_CLIENT_NAME = "Nexus Chat Tools";
    private static final String CORE_HEALTH_CHECK_PATH = "/core/ai-tools/products?limit=1";
    private static final String CHAT_HEALTH_CHECK_PATH = "/core/chat-tools/org-overview";
    private static final String CORE_RESOURCE = "seeder/nexus-core-ai-tools.json";
    private static final String CHAT_RESOURCE = "seeder/nexus-chat-tools.json";
    private static final String DEFAULT_CONNECTION_URL = "http://localhost:8081";

    @Transactional
    public Map<String, Object> seedNexusCoreAiTools() {
        return seed(CORE_CLIENT_NAME, CORE_HEALTH_CHECK_PATH, CORE_RESOURCE, null);
    }

    @Transactional
    public Map<String, Object> seedNexusCoreAiTools(JsonNode customJsonNode) {
        return seed(CORE_CLIENT_NAME, CORE_HEALTH_CHECK_PATH, CORE_RESOURCE, customJsonNode);
    }

    /**
     * Seeds the chat-only tool surface. Separated from the admin surface so a chat answer can never
     * call the raw, page-oriented endpoints.
     */
    @Transactional
    public Map<String, Object> seedNexusChatTools() {
        return seed(CHAT_CLIENT_NAME, CHAT_HEALTH_CHECK_PATH, CHAT_RESOURCE, null);
    }

    private Map<String, Object> seed(String clientName, String healthCheckPath,
            String resourcePath, JsonNode customJsonNode) {
        log.info("Starting {} seeding...", clientName);

        ClientConfig client = getOrCreateClient(clientName, healthCheckPath);
        log.info("Using client config '{}' with id {}", clientName, client.getClientConfigId());

        JsonNode toolsNode = customJsonNode != null
                ? customJsonNode.get("tools")
                : loadConfiguration(resourcePath);
        if (toolsNode == null || !toolsNode.isArray()) {
            throw new IllegalArgumentException("Invalid JSON: 'tools' array not found");
        }

        int toolsCreated = 0;
        int paramsCreated = 0;
        int toolsSkipped = 0;
        List<String> createdTools = new ArrayList<>();
        List<String> skippedTools = new ArrayList<>();

        for (JsonNode toolNode : toolsNode) {
            String toolName = toolNode.get("toolName").asText();

            if (toolsConfigRepository.existsByToolName(toolName)) {
                log.info("Tool '{}' already exists, skipping...", toolName);
                toolsSkipped++;
                skippedTools.add(toolName);
                continue;
            }

            ToolsConfig toolConfig = ToolsConfig.builder()
                    .toolName(toolName)
                    .toolDescription(toolNode.get("toolDescription").asText())
                    .endpoint(toolNode.get("endpoint").asText())
                    .httpMethod(ToolsHttpMethod.valueOf(toolNode.get("httpMethod").asText()))
                    .isActive(true)
                    .clientConfig(client)
                    .build();

            ToolsConfig savedTool = toolsConfigRepository.save(toolConfig);
            toolsCreated++;
            createdTools.add(toolName);
            log.info("Created tool: {} (ID: {})", savedTool.getToolName(), savedTool.getToolsConfigId());

            JsonNode paramsNode = toolNode.get("params");
            if (paramsNode != null && paramsNode.isArray()) {
                for (JsonNode paramNode : paramsNode) {
                    ToolsParamConfig paramConfig = ToolsParamConfig.builder()
                            .paramName(paramNode.get("paramName").asText())
                            .paramType(ParamType.valueOf(paramNode.get("paramType").asText()))
                            .dataType(DataType.valueOf(paramNode.get("dataType").asText()))
                            .isRequired(paramNode.get("isRequired").asBoolean())
                            .defaultValue(parseDefaultValue(paramNode.get("defaultValue"),
                                    paramNode.get("dataType").asText()))
                            .description(paramNode.get("description").asText())
                            .isActive(true)
                            .toolsConfig(savedTool)
                            .build();

                    toolsParamConfigRepository.save(paramConfig);
                    paramsCreated++;
                    log.info("  Created param: {} ({})", paramConfig.getParamName(), paramConfig.getParamType());
                }
            }
        }

        log.info("{} seeding completed. Tools created: {}, Params created: {}, Tools skipped: {}",
                clientName, toolsCreated, paramsCreated, toolsSkipped);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("clientConfigId", client.getClientConfigId());
        result.put("clientName", client.getClientName());
        result.put("toolsCreated", toolsCreated);
        result.put("paramsCreated", paramsCreated);
        result.put("toolsSkipped", toolsSkipped);
        result.put("createdTools", createdTools);
        result.put("skippedTools", skippedTools);
        return result;
    }

    private ClientConfig getOrCreateClient(String clientName, String healthCheckPath) {
        String correctUrl = getConnectionUrl();
        ClientConfig client = clientConfigRepository.findByClientName(clientName)
                .orElseGet(() -> {
                    log.info("Creating new client config for {}", clientName);
                    return clientConfigRepository.save(ClientConfig.builder()
                            .clientName(clientName)
                            .connectionUrl(correctUrl)
                            .healthCheckPath(healthCheckPath)
                            .isActive(true)
                            .build());
                });

        if (!correctUrl.equals(client.getConnectionUrl())) {
            log.info("Updating client config '{}' connection URL from {} to {}",
                    clientName, client.getConnectionUrl(), correctUrl);
            client.setConnectionUrl(correctUrl);
            client = clientConfigRepository.save(client);
        }
        return client;
    }

    private JsonNode loadConfiguration(String resourcePath) {
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            try (InputStream inputStream = resource.getInputStream()) {
                JsonNode rootNode = objectMapper.readTree(inputStream);
                JsonNode toolsNode = rootNode.get("tools");
                if (toolsNode == null || !toolsNode.isArray()) {
                    throw new IllegalStateException("Invalid configuration: 'tools' array not found in " + resourcePath);
                }
                return toolsNode;
            }
        } catch (Exception e) {
            log.error("Failed to load tool configuration {}", resourcePath, e);
            throw new IllegalStateException("Failed to load configuration: " + e.getMessage(), e);
        }
    }

    private Object parseDefaultValue(JsonNode defaultValueNode, String dataType) {
        if (defaultValueNode == null || defaultValueNode.isNull()) {
            return null;
        }
        try {
            switch (dataType) {
                case "INTEGER":
                    return defaultValueNode.asInt();
                case "BOOLEAN":
                    return defaultValueNode.asBoolean();
                case "STRING":
                    return defaultValueNode.asText();
                default:
                    return defaultValueNode.toString();
            }
        } catch (Exception e) {
            log.warn("Failed to parse default value for type {}: {}", dataType, e.getMessage());
            return defaultValueNode.toString();
        }
    }

    private String getConnectionUrl() {
        String url = System.getenv("NEXUS_CORE_URL");
        return url != null && !url.isBlank() ? url : DEFAULT_CONNECTION_URL;
    }
}
