package com.nexus.cms.chat.service.implementations;

import com.nexus.cms.chat.entities.ChatBotDraft;
import com.nexus.cms.chat.enums.BotDraftStatus;
import com.nexus.cms.chat.event.BotMentionEvent;
import com.nexus.cms.chat.model.BotDraftDto;
import com.nexus.cms.chat.model.ConversationMessagesDto;
import com.nexus.cms.chat.model.MessageSentEventDto;
import com.nexus.cms.chat.repositories.ChatBotDraftRepo;
import com.nexus.cms.chat.security.ChatIdentity;
import com.nexus.cms.chat.service.interfaces.BotDraftService;
import com.nexus.cms.chat.service.interfaces.ChatMessageProducerService;
import com.nexus.cms.chat.service.interfaces.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BotDraftServiceImpl implements BotDraftService {

    /** How long the asker has to approve a draft. */
    private static final Duration DRAFT_TTL = Duration.ofHours(24);

    private final ChatBotDraftRepo draftRepo;
    private final MessageService messageService;
    private final ChatMessageProducerService chatMessageProducerService;

    @Override
    @Transactional
    public BotDraftDto createDraft(BotMentionEvent event, String answer) {
        ChatBotDraft draft = new ChatBotDraft();
        draft.setChatConversationId(event.conversationId());
        draft.setAskedByParticipantId(event.askerParticipantId());
        draft.setAskedByOrgId(event.askerOrgId());
        draft.setQuestion(event.question());
        draft.setQuestionMessageId(event.questionMessageId());
        draft.setDraftText(answer);
        draft.setStatus(BotDraftStatus.PENDING);
        draft.setExpiresAt(Timestamp.from(Instant.now().plus(DRAFT_TTL)));
        draft.setClientMessageId("botdraft:" + UUID.randomUUID().toString().replace("-", ""));
        return toDto(draftRepo.save(draft));
    }

    @Override
    @Transactional
    public List<BotDraftDto> listPending(Long conversationId, ChatIdentity identity) {
        List<ChatBotDraft> drafts = draftRepo
                .findByChatConversationIdAndAskedByParticipantIdAndStatusOrderByCreatedAtDesc(
                        conversationId, identity.userId(), BotDraftStatus.PENDING);
        return drafts.stream()
                .filter(this::stillValid)
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public BotDraftDto getPendingForAsk(Long draftId, ChatIdentity identity, Long actingOrgId) {
        return toDto(requireOwnedPending(draftId, identity, actingOrgId));
    }

    @Override
    @Transactional
    public BotDraftDto updateAnswer(Long draftId, ChatIdentity identity, Long actingOrgId, String answer) {
        ChatBotDraft draft = requireOwnedPending(draftId, identity, actingOrgId);
        draft.setDraftText(answer);
        return toDto(draftRepo.save(draft));
    }

    @Override
    @Transactional
    public ConversationMessagesDto approve(Long draftId, ChatIdentity identity, Long actingOrgId,
            String finalText) {
        ChatBotDraft draft = requireOwnedPending(draftId, identity, actingOrgId);
        String text = finalText != null && !finalText.isBlank() ? finalText : draft.getDraftText();

        ConversationMessagesDto published = messageService.sendBotMessage(
                draft.getChatConversationId(),
                text,
                draft.getClientMessageId(),
                draft.getAskedByParticipantId(),
                draft.getQuestionMessageId());

        draft.setDraftText(text);
        draft.setStatus(BotDraftStatus.APPROVED);
        draft.setApprovedAt(Timestamp.from(Instant.now()));
        draft.setApprovedMessageId(published != null ? published.getChatMessageId() : null);
        draftRepo.save(draft);

        // Broadcast the approved message exactly like a normal send.
        if (published != null && published.getChatMessageId() != null) {
            try {
                chatMessageProducerService.publishMessageSent(MessageSentEventDto.builder()
                        .messageId(published.getChatMessageId())
                        .conversationId(draft.getChatConversationId())
                        .participantId(BotParticipantService.BOT_PARTICIPANT_ID)
                        .message(published)
                        .build());
            } catch (Exception e) {
                log.warn("Failed to publish approved bot message {}: {}",
                        published.getChatMessageId(), e.getMessage());
            }
        }
        return published;
    }

    @Override
    @Transactional
    public void discard(Long draftId, ChatIdentity identity, Long actingOrgId) {
        ChatBotDraft draft = requireOwnedPending(draftId, identity, actingOrgId);
        draft.setStatus(BotDraftStatus.DISCARDED);
        draftRepo.save(draft);
    }

    private ChatBotDraft requireOwnedPending(Long draftId, ChatIdentity identity, Long actingOrgId) {
        ChatBotDraft draft = draftRepo
                .findByBotDraftIdAndAskedByParticipantId(draftId, identity.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Draft not found"));

        if (actingOrgId != null) {
            if (draft.getAskedByOrgId() != null && !draft.getAskedByOrgId().equals(actingOrgId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Draft belongs to another organisation");
            }
            if (!identity.mayActFor(actingOrgId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Token does not belong to that organisation");
            }
        }

        if (draft.getStatus() != BotDraftStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Draft is no longer pending");
        }
        if (!stillValid(draft)) {
            draft.setStatus(BotDraftStatus.EXPIRED);
            draftRepo.save(draft);
            throw new ResponseStatusException(HttpStatus.GONE, "Draft has expired");
        }
        return draft;
    }

    private boolean stillValid(ChatBotDraft draft) {
        if (draft.getExpiresAt() == null) {
            return true;
        }
        boolean valid = draft.getExpiresAt().toInstant().isAfter(Instant.now());
        if (!valid && draft.getStatus() == BotDraftStatus.PENDING) {
            draft.setStatus(BotDraftStatus.EXPIRED);
            draftRepo.save(draft);
        }
        return valid;
    }

    private BotDraftDto toDto(ChatBotDraft draft) {
        return BotDraftDto.builder()
                .draftId(draft.getBotDraftId())
                .conversationId(draft.getChatConversationId())
                .askerParticipantId(draft.getAskedByParticipantId())
                .question(draft.getQuestion())
                .draftText(draft.getDraftText())
                .status(draft.getStatus() != null ? draft.getStatus().name() : null)
                .createdAt(draft.getCreatedAt())
                .expiresAt(draft.getExpiresAt())
                .build();
    }
}
