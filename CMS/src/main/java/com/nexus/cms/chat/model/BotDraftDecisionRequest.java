package com.nexus.cms.chat.model;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Asker's approval of a draft. {@code finalText} lets the UI correct the text and approve in one
 * step; when omitted the stored draft text is published.
 *
 * <p>The asker's identity comes from the validated token, never from this body.
 */
@Data
public class BotDraftDecisionRequest {

    @Size(max = 5000, message = "finalText cannot exceed 5000 characters")
    private String finalText;
}
