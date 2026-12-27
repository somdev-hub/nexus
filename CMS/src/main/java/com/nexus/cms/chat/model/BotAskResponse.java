package com.nexus.cms.chat.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Answer returned by NexusBuddy's internal chat endpoint.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BotAskResponse {

    private String answer;
    private boolean throttled;
}
