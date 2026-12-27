package com.nexus.cms.chat.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * What the asker wants NexusBuddy to change about a draft.
 *
 * <p>This is an <b>instruction</b>, not the replacement text: the assistant is asked again and
 * produces a fresh private draft. Publishing stays a separate, explicit decision.
 *
 * <p>The asker's identity comes from the validated token, never from this body.
 */
@Data
public class BotDraftUpdateRequest {

    @NotBlank(message = "instruction is required")
    @Size(max = 2000, message = "instruction cannot exceed 2000 characters")
    private String instruction;
}
