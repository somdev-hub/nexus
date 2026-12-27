package com.nexus.iam.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Data
@Component
@PropertySource("classpath:application-urls.properties")
public class NexusBuddyWebConstants {

    @Value("${nexusbuddy.admin.url}")
    private String nexusbuddyAdmin;

    @Value("${nexusbuddy.admin.client-insights.url}")
    private String nexusbuddyAdminClientInsights;

    @Value("${nexusbuddy.admin.seeder.nexus-core-ai-tools.url}")
    private String nexusbuddyAdminSeederNexusCoreAiTools;

    @Value("${nexusbuddy.admin.seeder.nexus-core-ai-tools.status.url}")
    private String nexusbuddyAdminSeederNexusCoreAiToolsStatus;

    @Value("${nexusbuddy.admin.client-configs.url}")
    private String nexusbuddyAdminClientConfigs;

    @Value("${nexusbuddy.admin.tools-configs.url}")
    private String nexusbuddyAdminToolsConfigs;

    @Value("${nexusbuddy.admin.tools-param-configs.url}")
    private String nexusbuddyAdminToolsParamConfigs;

    @Value("${nexusbuddy.admin.dashboard.url}")
    private String nexusbuddyAdminDashboard;

    @Value("${nexusbuddy.admin.client-insights.by-client-id.tools.url}")
    private String nexusbuddyAdminClientInsightsByClientIdTools;

    @Value("${nexusbuddy.admin.client-insights.by-client-id.logs.url}")
    private String nexusbuddyAdminClientInsightsByClientIdLogs;

    @Value("${nexusbuddy.api.chat.url}")
    private String nexusbuddyApiChat;

    @Value("${nexusbuddy.api.conversations.url}")
    private String nexusbuddyApiConversations;

    @Value("${nexusbuddy.api.conversations.by-id.url}")
    private String nexusbuddyApiConversationsById;
}
