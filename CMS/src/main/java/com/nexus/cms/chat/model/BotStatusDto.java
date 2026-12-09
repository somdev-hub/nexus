package com.nexus.cms.chat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Private status update about the assistant, delivered only to the asker.
 *
 * <p>States: {@code THINKING}, {@code DRAFT_READY}, {@code THROTTLED}, {@code FAILED}.
 *
 * <p>Field names are part of the API contract with the suite UI.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotStatusDto {

    private Long conversationId;
    private Long draftId;
    private String status;
    private String message;
}
