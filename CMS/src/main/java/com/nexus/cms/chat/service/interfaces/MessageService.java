package com.nexus.cms.chat.service.interfaces;

import com.nexus.cms.chat.model.ChatMessageRequestDto;
import com.nexus.cms.chat.model.ConversationMessagesDto;
import com.nexus.cms.chat.security.ChatIdentity;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MessageService {

    /**
     * Send a message as the resolved identity.
     *
     * <p>The caller's {@code participantId} and {@code orgId} are never trusted as facts: they are
     * checked against {@code identity} (which comes from a validated token) and against the
     * participant row of the conversation.
     *
     * @param message    message payload
     * @param files      optional attachments
     * @param identity   caller resolved from the token / STOMP principal
     * @param actingOrgId organisation the caller claims to act for, may be null
     */
    ResponseEntity<ConversationMessagesDto> sendMessage(@Valid ChatMessageRequestDto message, List<MultipartFile> files,
            ChatIdentity identity, Long actingOrgId);

    ResponseEntity<?> editMessage(@Valid ChatMessageRequestDto message, ChatIdentity identity, Long actingOrgId);

    ResponseEntity<?> sendMultimediaMessage(List<MultipartFile> files, ChatIdentity identity);

    /**
     * Persist a message authored by the assistant.
     *
     * <p>This is the only way a bot message enters a conversation: it bypasses the client-facing
     * validation (the bot id is negative), is idempotent on {@code clientMessageId} and is called
     * only after the asker approves a draft.
     *
     * @param conversationId          conversation to publish in
     * @param text                    final, asker-approved text
     * @param clientMessageId         idempotency key, normally {@code botdraft:<id>}
     * @param approvedByParticipantId asker who approved; notified neither as recipient nor as author
     * @param repliedToMessageId      message being answered, quoted by the chat UI, may be null
     * @return the published message
     */
    ConversationMessagesDto sendBotMessage(Long conversationId, String text, String clientMessageId,
            Long approvedByParticipantId, Long repliedToMessageId);
}
