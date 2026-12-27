package com.nexus.cms.chat.event;

/**
 * Raised when a participant mentions the assistant in a conversation.
 *
 * @param conversationId     conversation the mention happened in
 * @param questionMessageId  persisted message that holds the question; the answer replies to it
 * @param askerParticipantId person who asked; the only recipient of the draft
 * @param askerOrgId         organisation the answer must be scoped to
 * @param askerPrincipalName STOMP principal the private draft is delivered to
 * @param question           the message text
 */
public record BotMentionEvent(
        Long conversationId,
        Long questionMessageId,
        Long askerParticipantId,
        Long askerOrgId,
        String askerPrincipalName,
        String question) {
}
