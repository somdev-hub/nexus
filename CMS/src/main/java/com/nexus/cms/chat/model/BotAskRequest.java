package com.nexus.cms.chat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request body sent to NexusBuddy's internal chat endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotAskRequest {

    private Long orgId;
    private String orgType;
    private Long actorUserId;
    private String question;
    private List<BotAskMessage> history;
    private String conversationType;
    private String conversationName;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BotAskMessage {
        private String role;
        private String content;
    }
}
