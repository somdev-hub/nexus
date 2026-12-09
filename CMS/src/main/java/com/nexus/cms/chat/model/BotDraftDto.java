package com.nexus.cms.chat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * A bot draft as shown to the person who asked.
 *
 * <p>Field names are part of the API contract with the suite UI, which reads {@code draftId},
 * {@code conversationId} and {@code askerParticipantId}. Only ever returned on the asker's private
 * channel or their own REST request, never on the conversation topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotDraftDto {

    private Long draftId;
    private Long conversationId;
    private Long askerParticipantId;
    private String question;
    private String draftText;
    private String status;
    private Timestamp createdAt;
    private Timestamp expiresAt;
}
