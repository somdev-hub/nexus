package com.nexus.nexusbuddy.payload;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request sent by CMS when the bot is mentioned inside a conversation.
 *
 * <p>The organization, its type and the asking user are supplied by CMS after it has validated
 * them against the caller's JWT. NexusBuddy treats them as the complete scope of the answer: no
 * other organization is ever visible, regardless of what the language model is asked.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotChatRequest {

    @NotNull(message = "orgId is required")
    private Long orgId;

    /** Organization type of the asker (RETAILER, SUPPLIER, LOGISTICS...). */
    private String orgType;

    /** The user who asked; used for audit headers, never for authorization. */
    private Long actorUserId;

    @NotBlank(message = "question is required")
    @Size(max = 4000, message = "question must not exceed 4000 characters")
    private String question;

    /** Recent conversation messages, oldest first, so the answer can follow the thread. */
    private List<ChatMessage> history;

    /** DIRECT or GROUP; only used to shape the tone of the answer. */
    private String conversationType;

    /** Display name of the conversation, when available. */
    private String conversationName;
}
