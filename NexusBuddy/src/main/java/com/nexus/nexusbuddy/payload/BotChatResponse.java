package com.nexus.nexusbuddy.payload;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Answer produced for a conversation mention.
 *
 * <p>The answer is a draft: CMS shows it only to the person who asked until that person approves
 * it, so nothing here is broadcast.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotChatResponse {

    private String answer;

    private Instant answeredAt;

    /** True when the question was throttled and the answer is only a short notice. */
    private boolean throttled;
}
