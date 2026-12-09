package com.nexus.cms.chat.service.implementations;

import com.nexus.cms.chat.client.NexusBuddyClient;
import com.nexus.cms.chat.entities.ChatConversation;
import com.nexus.cms.chat.entities.ChatConversationParticipant;
import com.nexus.cms.chat.entities.ChatMessage;
import com.nexus.cms.chat.event.BotMentionEvent;
import com.nexus.cms.chat.model.BotAskRequest;
import com.nexus.cms.chat.model.BotAskResponse;
import com.nexus.cms.chat.model.BotDraftDto;
import com.nexus.cms.chat.model.BotStatusDto;
import com.nexus.cms.chat.repositories.ChatConversationRepo;
import com.nexus.cms.chat.repositories.ChatMessageRepo;
import com.nexus.cms.chat.service.interfaces.BotDraftService;
import com.nexus.cms.chat.security.ChatIdentity;
import com.nexus.cms.util.StompPrincipalNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Turns a mention into a private draft.
 *
 * <p>Runs off the request thread, so a slow model never delays the sender's message. The draft is
 * delivered only on the asker's {@code /user/queue/chat/bot-drafts} channel; the conversation topic
 * is untouched until the asker approves it.
 *
 * <p>A simple per-asker sliding window protects the model from abuse. When the limit is hit the
 * asker still receives a short private notice — the bot is never silently absent.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BotOrchestrator {

    private static final int HISTORY_LIMIT = 20;

    private final NexusBuddyClient nexusBuddyClient;
    private final BotDraftService botDraftService;
    private final BotParticipantService botParticipantService;
    private final ChatConversationRepo conversationRepo;
    private final ChatMessageRepo messageRepo;
    private final SimpMessagingTemplate messagingTemplate;
    private final SimpUserRegistry userRegistry;

    @Value("${chat.bot.max-questions-per-window:5}")
    private int maxQuestionsPerWindow;

    @Value("${chat.bot.window-minutes:10}")
    private int windowMinutes;

    private final Map<String, Deque<Instant>> windows = new ConcurrentHashMap<>();

    @Async
    @EventListener
    public void onMention(BotMentionEvent event) {
        try {
            handle(event);
        } catch (Exception e) {
            log.error("Bot orchestration failed for conversation {}: {}",
                    event.conversationId(), e.getMessage(), e);
            sendStatus(event, "FAILED", "NexusBuddy could not answer right now. Please try again later.", null);
        }
    }

    private void handle(BotMentionEvent event) {
        ChatConversation conversation = conversationRepo
                .findByIdWithParticipants(event.conversationId())
                .orElse(null);
        if (conversation == null) {
            log.warn("Bot mention for unknown conversation {}", event.conversationId());
            return;
        }

        ChatConversationParticipant bot = botParticipantService.ensureBotParticipant(conversation);
        log.debug("Bot participant {} ready in conversation {}", bot.getParticipantId(),
                conversation.getChatConversationId());

        String key = event.conversationId() + ":" + event.askerParticipantId();
        if (isThrottled(key)) {
            sendStatus(event, "THROTTLED",
                    "You are asking NexusBuddy quite often. Please wait a few minutes before trying again.", null);
            return;
        }

        sendStatus(event, "THINKING", "NexusBuddy is looking that up…", null);

        String orgType = resolveOrgType(conversation, event.askerParticipantId());
        BotAskRequest request = BotAskRequest.builder()
                .orgId(event.askerOrgId() != null ? event.askerOrgId() : conversation.getOrgId())
                .orgType(orgType)
                .actorUserId(event.askerParticipantId())
                .question(event.question())
                .conversationType(conversation.getChatConversationType() != null
                        ? conversation.getChatConversationType().name() : null)
                .conversationName(conversation.getChatConversationName())
                .history(buildHistory(conversation.getChatConversationId()))
                .build();

        BotAskResponse response = nexusBuddyClient.ask(request);
        if (response == null || response.getAnswer() == null || response.getAnswer().isBlank()) {
            sendStatus(event, "FAILED", "NexusBuddy could not find an answer to that.", null);
            return;
        }

        BotDraftDto draft = botDraftService.createDraft(event, response.getAnswer());
        sendDraft(event, draft);
        sendStatus(event, "DRAFT_READY", "NexusBuddy drafted an answer for you to review.", draft.getDraftId());
    }

    /**
     * Ask the assistant to redo a private draft, following the asker's instruction.
     *
     * <p>Nothing is published: the answer replaces the pending draft and stays private. The asker
     * then approves or discards it as usual. Runs on the request thread because the caller waits
     * for the new draft; the UI shows progress meanwhile.
     *
     * @param draftId     the pending draft to redo
     * @param identity    asker resolved from the token
     * @param actingOrgId organisation the asker is acting in
     * @param instruction what should change about the answer
     * @return the regenerated draft
     */
    public BotDraftDto revise(Long draftId, ChatIdentity identity, Long actingOrgId, String instruction) {
        BotDraftDto current = botDraftService.getPendingForAsk(draftId, identity, actingOrgId);
        ChatConversation conversation = conversationRepo
                .findByIdWithParticipants(current.getConversationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));

        String key = current.getConversationId() + ":" + identity.userId();
        if (isThrottled(key)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "You are asking NexusBuddy quite often. Please wait a few minutes.");
        }

        String principal = StompPrincipalNames.of(identity.userId(), identity.orgId());
        sendStatus(current.getConversationId(), identity.userId(), principal, "THINKING",
                "NexusBuddy is rewriting that answer…", null);

        String orgType = resolveOrgType(conversation, identity.userId());
        Long askerOrgId = actingOrgId != null ? actingOrgId
                : (identity.orgId() != null ? identity.orgId() : conversation.getOrgId());
        BotAskRequest request = BotAskRequest.builder()
                .orgId(askerOrgId)
                .orgType(orgType)
                .actorUserId(identity.userId())
                .question(revisionQuestion(current, instruction))
                .conversationType(conversation.getChatConversationType() != null
                        ? conversation.getChatConversationType().name() : null)
                .conversationName(conversation.getChatConversationName())
                .history(buildHistory(current.getConversationId()))
                .build();

        BotAskResponse response;
        try {
            response = nexusBuddyClient.ask(request);
        } catch (Exception e) {
            log.error("Bot revision failed for draft {}: {}", draftId, e.getMessage(), e);
            sendStatus(current.getConversationId(), identity.userId(), principal, "FAILED",
                    "NexusBuddy could not revise that answer right now.", null);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "NexusBuddy could not revise that answer right now.");
        }
        if (response == null || response.getAnswer() == null || response.getAnswer().isBlank()) {
            sendStatus(current.getConversationId(), identity.userId(), principal, "FAILED",
                    "NexusBuddy could not revise that answer.", null);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "NexusBuddy could not revise that answer.");
        }

        BotDraftDto updated = botDraftService.updateAnswer(draftId, identity, actingOrgId, response.getAnswer());
        deliver(updated.getConversationId(), identity.userId(), principal, "/queue/chat/bot-drafts", updated);
        sendStatus(updated.getConversationId(), identity.userId(), principal, "DRAFT_READY",
                "NexusBuddy rewrote the answer for you to review.", updated.getDraftId());
        return updated;
    }

    /** The prompt that turns "the asker wants it changed like this" into a fresh answer. */
    private String revisionQuestion(BotDraftDto draft, String instruction) {
        return "A person asked you this in a chat: \""
                + (draft.getQuestion() != null ? draft.getQuestion() : "(not recorded)") + "\"\n\n"
                + "You replied with this draft: \"" + draft.getDraftText() + "\"\n\n"
                + "They want it changed: \"" + instruction + "\"\n\n"
                + "Write the revised answer. Return only the answer text, ready to post in the chat.";
    }

    private List<BotAskRequest.BotAskMessage> buildHistory(Long conversationId) {
        List<ChatMessage> latest = messageRepo.findLatestMessages(conversationId, PageRequest.of(0, HISTORY_LIMIT));
        if (latest == null || latest.isEmpty()) {
            return Collections.emptyList();
        }
        List<ChatMessage> chronological = new ArrayList<>(latest);
        Collections.reverse(chronological);

        List<BotAskRequest.BotAskMessage> history = new ArrayList<>();
        for (ChatMessage message : chronological) {
            if (message.getChatMessageText() == null || message.getChatMessageText().isBlank()) {
                continue;
            }
            ChatConversationParticipant sender = message.getChatConversationParticipant();
            boolean fromBot = sender != null && botParticipantService.isBot(sender);
            history.add(BotAskRequest.BotAskMessage.builder()
                    .role(fromBot ? "assistant" : "user")
                    .content(message.getChatMessageText())
                    .build());
        }
        return history;
    }

    private String resolveOrgType(ChatConversation conversation, Long askerId) {
        return conversation.getChatConversationParticipants().stream()
                .filter(p -> p.getParticipantId() != null && p.getParticipantId().equals(askerId))
                .map(ChatConversationParticipant::getOrgType)
                .filter(type -> type != null && !type.isBlank())
                .findFirst()
                .orElse(null);
    }

    private boolean isThrottled(String key) {
        Instant cutoff = Instant.now().minusSeconds(windowMinutes * 60L);
        Deque<Instant> window = windows.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (window) {
            while (!window.isEmpty() && window.peekFirst().isBefore(cutoff)) {
                window.pollFirst();
            }
            if (window.size() >= maxQuestionsPerWindow) {
                return true;
            }
            window.addLast(Instant.now());
            return false;
        }
    }

    private void sendDraft(BotMentionEvent event, BotDraftDto draft) {
        deliver(event.conversationId(), event.askerParticipantId(), event.askerPrincipalName(),
                "/queue/chat/bot-drafts", draft);
    }

    private void sendStatus(BotMentionEvent event, String state, String message, Long draftId) {
        sendStatus(event.conversationId(), event.askerParticipantId(), event.askerPrincipalName(),
                state, message, draftId);
    }

    private void sendStatus(Long conversationId, Long askerParticipantId, String expectedPrincipal,
            String state, String message, Long draftId) {
        deliver(conversationId, askerParticipantId, expectedPrincipal, "/queue/chat/bot-status",
                BotStatusDto.builder()
                        .conversationId(conversationId)
                        .status(state)
                        .message(message)
                        .draftId(draftId)
                        .build());
    }

    /**
     * Deliver a private payload to every live session of the asker.
     *
     * <p>The recipient name is <b>not</b> assumed from the token: the STOMP user
     * registry is the only authority on how a session actually identified
     * itself on CONNECT. Building the name from claims used to mismatch when the
     * session and the request carried different organisation ids, and Spring
     * drops a user destination that matches no session without any error — the
     * exact reason a draft could only be seen after a page reload.
     *
     * <p>When no live session is found the payload is still sent to the expected
     * principal (so the behaviour is unchanged for a correctly named session),
     * and the connected names are logged so the mismatch is visible.
     */
    private void deliver(Long conversationId, Long askerParticipantId, String expectedPrincipal,
            String destination, Object payload) {
        for (String principalName : askerPrincipals(askerParticipantId, expectedPrincipal)) {
            try {
                messagingTemplate.convertAndSendToUser(principalName, destination, payload);
                log.debug("Bot {} delivered to principal {} (conversation {})",
                        destination, principalName, conversationId);
            } catch (Exception e) {
                log.warn("Failed to deliver bot {} to {}: {}", destination, principalName,
                        e.getMessage());
            }
        }
    }

    private List<String> askerPrincipals(Long askerParticipantId, String expected) {
        try {
            List<String> live = userRegistry.getUsers().stream()
                    .map(SimpUser::getName)
                    .filter(name -> Objects.equals(
                            StompPrincipalNames.userIdOf(name),
                            askerParticipantId))
                    .toList();
            if (!live.isEmpty()) {
                if (!live.contains(expected)) {
                    log.info("Bot delivery: asker {} is connected as {} (expected {}); using the live session",
                            askerParticipantId, live, expected);
                }
                return live;
            }
            log.warn("Bot delivery: asker {} has no live WebSocket session (expected {}). "
                            + "Connected principals: {}. The draft remains available on reload.",
                    askerParticipantId, expected,
                    userRegistry.getUsers().stream().map(SimpUser::getName).toList());
        } catch (Exception e) {
            log.warn("Bot delivery: could not read the STOMP user registry: {}", e.getMessage());
        }
        return List.of(expected);
    }
}
