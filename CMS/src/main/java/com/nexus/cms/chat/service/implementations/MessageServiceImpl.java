package com.nexus.cms.chat.service.implementations;

import com.nexus.cms.chat.entities.*;
import com.nexus.cms.chat.enums.ChatConversationType;
import com.nexus.cms.chat.enums.ChatMessageStatus;
import com.nexus.cms.chat.enums.ChatMessageType;
import com.nexus.cms.chat.event.BotMentionEvent;
import com.nexus.cms.chat.model.ChatMessageRequestDto;
import com.nexus.cms.chat.model.ConversationMessagesDto;
import com.nexus.cms.chat.repositories.ChatConversationRepo;
import com.nexus.cms.chat.repositories.ChatMessageIndividualStatusRepo;
import com.nexus.cms.chat.repositories.ChatMessageRepo;
import com.nexus.cms.chat.security.ChatIdentity;
import com.nexus.cms.chat.security.ChatIdentityService;
import com.nexus.cms.chat.service.interfaces.MessageService;
import com.nexus.cms.exception.ResourceNotFoundException;
import com.nexus.cms.exception.ServiceLevelException;
import com.nexus.cms.util.CommonConstants;
import com.nexus.cms.util.CommonUtils;
import com.nexus.cms.util.RestService;
import com.nexus.cms.util.StompPrincipalNames;
import com.nexus.cms.util.WebConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageServiceImpl implements MessageService {

    private final RestService restService;
    private final ChatConversationRepo chatConversationRepo;
    private final WebConstants webConstants;
    private final ModelMapper modelMapper;
    private final CommonUtils commonUtils;
    private final ChatMessageRepo chatMessageRepo;
    private final ChatMessageIndividualStatusRepo chatMessageIndividualStatusRepo;
    private final org.springframework.messaging.simp.SimpMessagingTemplate messagingTemplate;
    private final ChatIdentityService chatIdentityService;
    private final BotParticipantService botParticipantService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public ResponseEntity<ConversationMessagesDto> sendMessage(ChatMessageRequestDto message, List<MultipartFile> files,
            ChatIdentity identity, Long actingOrgId) {
        try {
            ChatConversation chatConversation = chatConversationRepo.findByIdWithParticipants(message.getChatConversationId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "ChatConversation",
                            "id",
                            message.getChatConversationId()));

            // The sender is whoever the token says it is. The id in the request body is a claim,
            // not a fact: it is overwritten below once the participant row has been verified.
            Long senderParticipantId = identity.userId();
            ChatConversationParticipant chatConversationParticipant = chatConversation.getChatConversationParticipants()
                    .stream()
                    .filter(participant -> senderParticipantId.equals(participant.getParticipantId()))
                    .findFirst()
                    .orElse(null);

            chatIdentityService.assertParticipantMatches(chatConversationParticipant, identity, actingOrgId);
            message.setParticipantId(senderParticipantId);

            // Cannot send messages in a blocked conversation
            if (Boolean.TRUE.equals(chatConversationParticipant.getIsBlocked())) {
                return ResponseEntity.badRequest().build();
            }

            // Idempotency: if a message with the same clientMessageId already exists, return it
            if (message.getClientMessageId() != null && !message.getClientMessageId().isBlank()) {
                java.util.Optional<ChatMessage> existing = chatMessageRepo
                        .findByChatConversation_ChatConversationIdAndClientMessageId(
                                message.getChatConversationId(), message.getClientMessageId());
                if (existing.isPresent()) {
                    ConversationMessagesDto dto = toDto(existing.get(), chatConversation);
                    return ResponseEntity.ok(dto);
                }
            }

            ChatMessage chatMessage = modelMapper.map(message, ChatMessage.class);
            // CRITICAL: Explicitly clear the ID to ensure this is treated as a NEW entity
            // The DTO may contain chatMessageId from client retries, which would cause
            // Hibernate to treat it as a detached existing entity with version=null
            chatMessage.setChatMessageId(null);
            chatMessage.setChatMessageStatus(ChatMessageStatus.SENT);
            chatMessage.setChatConversationParticipant(chatConversationParticipant);
            chatMessage.setChatConversation(chatConversation);

            chatMessage = chatMessageRepo.save(chatMessage);
            ChatMessage finalChatMessage1 = chatMessage;
            List<ChatMessageIndividualStatus> chatMessageIndividualStatuses = chatConversation
                    .getChatConversationParticipants().stream().map(participant -> {
                        if (!participant.equals(chatConversationParticipant) && !botParticipantService.isBot(participant)) {
                            ChatMessageIndividualStatus status = new ChatMessageIndividualStatus();
                            status.setParticipant(participant);
                            status.setChatMessage(finalChatMessage1);
                            status.setStatus(ChatMessageStatus.SENT);
                            return status;
                        }

                        return null;
                    }).filter(Objects::nonNull).toList();

            chatMessageIndividualStatusRepo.saveAll(chatMessageIndividualStatuses);

            ChatMessage finalChatMessage = chatMessage;
            List<ChatMessageAttachment> attachments = new ArrayList<>();
            if (!ObjectUtils.isEmpty(message.getChatMessageAttachmentList())) {
                message.getChatMessageAttachmentList()
                        .forEach(attachment -> attachment.setChatMessage(finalChatMessage));
                attachments.addAll(message.getChatMessageAttachmentList());
            }

            if (!ObjectUtils.isEmpty(files)) {
                Map<String, String> headers = new ConcurrentHashMap<>();
                headers.put(CommonConstants.CONTENT_TYPE, CommonConstants.MULTIPART_FORM_DATA);
                headers.put(CommonConstants.AUTHORIZATION, commonUtils.getToken());
                UriComponentsBuilder url = UriComponentsBuilder.fromUriString(
                        webConstants.getDmsIndividualDocumentUploadUrl());

                files.forEach(file -> {
                    Map<String, Object> payload = new ConcurrentHashMap<>();
                    Map<String, Object> dto = new HashMap<>();
                    dto.put("userId", chatConversationParticipant.getParticipantId());
                    dto.put("fileName", file.getOriginalFilename());
                    dto.put("remarks", "conversation_" + chatConversation.getChatConversationId() + "_message_"
                            + finalChatMessage.getChatMessageId() + "_" + new Timestamp(System.currentTimeMillis()));
                    dto.put("documentType", "CHAT_MESSAGE_ATTACHMENT");

                    payload.put("file", file);
                    payload.put("dto", dto);

                    ResponseEntity<?> dmsResponse = restService.cmsRestCall(url.toUriString(), payload, headers,
                            HttpMethod.POST, chatConversation.getOrgId());
                    if (dmsResponse.getStatusCode().is2xxSuccessful() && !ObjectUtils.isEmpty(dmsResponse.getBody())) {
                        String documentUrl = commonUtils.parseAndGetDocumentUrl(dmsResponse);
                        ChatMessageAttachment chatMessageAttachment = new ChatMessageAttachment();
                        chatMessageAttachment.setChatMessage(finalChatMessage);
                        chatMessageAttachment.setFilePath(documentUrl);
                        chatMessageAttachment.setFileName(file.getOriginalFilename());
                        chatMessageAttachment.setAttachmentType(
                                commonUtils.validateAttachmentType(Objects.requireNonNull(file.getContentType())));
                        attachments.add(chatMessageAttachment);
                    }
                });

            }
            chatMessage.setChatMessageAttachmentList(attachments);
            chatMessage = chatMessageRepo.save(chatMessage);

            updateConversationMetadata(chatConversation, chatMessage, chatConversationParticipant);

            Set<Long> mentionedParticipantIds = message.getMentionedParticipantIds() != null
                    ? new HashSet<>(message.getMentionedParticipantIds())
                    : Collections.emptySet();

            pushNotifications(
                    chatConversation,
                    chatMessage,
                    chatConversationParticipant,
                    mentionedParticipantIds,
                    Set.of(senderParticipantId));

            ConversationMessagesDto conversationMessagesDto = toDto(chatMessage, chatConversation);

            // A mention of the assistant starts a private draft; nothing is published to the
            // conversation until the asker approves it.
            publishBotMention(chatConversation, chatConversationParticipant, chatMessage, message, identity,
                    actingOrgId);

            return ResponseEntity.ok(conversationMessagesDto);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "MessageServiceImpl",
                    "Failed to send message",
                    "sendMesssage",
                    e.getClass().getSimpleName(),
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> editMessage(ChatMessageRequestDto message, ChatIdentity identity, Long actingOrgId) {
        try {
            ChatMessage chatMessage = chatMessageRepo.findById(message.getChatMessageId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "ChatMessage",
                            "id",
                            message.getChatMessageId()));

            ChatConversationParticipant author = chatMessage.getChatConversationParticipant();
            chatIdentityService.assertParticipantMatches(author, identity, actingOrgId);

            chatMessage.setChatMessageText(message.getChatMessageText());
            chatMessage.setIsEdited(true);
            chatMessage = chatMessageRepo.save(chatMessage);
            return ResponseEntity.ok(chatMessage);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "MessageServiceImpl",
                    "Failed to edit message",
                    "editMesssage",
                    e.getClass().getSimpleName(),
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> sendMultimediaMessage(List<MultipartFile> files, ChatIdentity identity) {
        Long participantId = identity.userId();
        if (ObjectUtils.isEmpty(files) || ObjectUtils.isEmpty(participantId)) {
            throw new IllegalArgumentException("Files and participant identity must be provided");
        }
        try {
            Map<String, String> headers = new ConcurrentHashMap<>();
            headers.put(CommonConstants.CONTENT_TYPE, CommonConstants.MULTIPART_FORM_DATA);
            headers.put(CommonConstants.AUTHORIZATION, commonUtils.getToken());
            UriComponentsBuilder url = UriComponentsBuilder.fromUriString(
                    webConstants.getDmsIndividualDocumentUploadUrl());

            List<ChatMessageAttachment> chatMessageAttachments = files.stream().map(file -> {
                Map<String, Object> payload = new ConcurrentHashMap<>();
                Map<String, Object> dto = new HashMap<>();
                dto.put("userId", participantId);
                dto.put("fileName", file.getOriginalFilename());
                dto.put("remarks",
                        "multimedia_message_" + participantId + "_" + new Timestamp(System.currentTimeMillis()));
                dto.put("documentType", "CHAT_MESSAGE_ATTACHMENT");

                payload.put("file", file);
                payload.put("dto", dto);

                ResponseEntity<?> dmsResponse = restService.cmsRestCall(url.toUriString(), payload, headers,
                        HttpMethod.POST, 1L);
                if (dmsResponse.getStatusCode().is2xxSuccessful() && !ObjectUtils.isEmpty(dmsResponse.getBody())) {
                    JSONObject dmsResponseBody = new JSONObject(dmsResponse.getBody().toString());
                    String documentUrl = dmsResponseBody.optString("documentUrl");
                    ChatMessageAttachment chatMessageAttachment = new ChatMessageAttachment();
                    chatMessageAttachment.setFilePath(documentUrl);
                    chatMessageAttachment.setFileName(file.getOriginalFilename());
                    chatMessageAttachment.setAttachmentType(
                            commonUtils.validateAttachmentType(Objects.requireNonNull(file.getContentType())));
                    return chatMessageAttachment;
                }
                return null;
            }).filter(Objects::nonNull).toList();

            return ResponseEntity.ok(chatMessageAttachments);
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "MessageServiceImpl",
                    "Failed to send multimedia message",
                    "sendMultimediaMesssage",
                    e.getClass().getSimpleName(),
                    e.getMessage());
        }
    }

    @Override
    @Transactional
    public ConversationMessagesDto sendBotMessage(Long conversationId, String text, String clientMessageId,
            Long approvedByParticipantId, Long repliedToMessageId) {
        ChatConversation chatConversation = chatConversationRepo.findByIdWithParticipants(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("ChatConversation", "id", conversationId));

        // Idempotent approval: a retried approve returns the already published message.
        if (clientMessageId != null && !clientMessageId.isBlank()) {
            Optional<ChatMessage> existing = chatMessageRepo
                    .findByChatConversation_ChatConversationIdAndClientMessageId(conversationId, clientMessageId);
            if (existing.isPresent()) {
                return toDto(existing.get(), chatConversation);
            }
        }

        ChatConversationParticipant bot = botParticipantService.ensureBotParticipant(chatConversation);

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setChatConversation(chatConversation);
        chatMessage.setChatConversationParticipant(bot);
        chatMessage.setChatMessageText(text);
        chatMessage.setChatMessageType(ChatMessageType.TEXT);
        chatMessage.setChatMessageStatus(ChatMessageStatus.SENT);
        chatMessage.setClientMessageId(clientMessageId);
        // Quote the question this answer belongs to, so the UI renders the
        // approved reply in a reply thread underneath it.
        if (repliedToMessageId != null) {
            boolean sameConversation = chatMessageRepo.findById(repliedToMessageId)
                    .map(repliedTo -> repliedTo.getChatConversation() != null
                            && conversationId.equals(repliedTo.getChatConversation().getChatConversationId()))
                    .orElse(false);
            if (sameConversation) {
                chatMessage.setRepliedToMessageId(repliedToMessageId);
            }
        }
        chatMessage = chatMessageRepo.save(chatMessage);

        ChatMessage persisted = chatMessage;
        List<ChatMessageIndividualStatus> statuses = chatConversation.getChatConversationParticipants().stream()
                .filter(participant -> !botParticipantService.isBot(participant))
                .filter(participant -> approvedByParticipantId == null
                        || !approvedByParticipantId.equals(participant.getParticipantId()))
                .map(participant -> {
                    ChatMessageIndividualStatus status = new ChatMessageIndividualStatus();
                    status.setParticipant(participant);
                    status.setChatMessage(persisted);
                    status.setStatus(ChatMessageStatus.SENT);
                    return status;
                })
                .toList();
        chatMessageIndividualStatusRepo.saveAll(statuses);

        updateConversationMetadata(chatConversation, persisted, bot);

        Set<Long> exclusions = new HashSet<>();
        exclusions.add(BotParticipantService.BOT_PARTICIPANT_ID);
        if (approvedByParticipantId != null) {
            exclusions.add(approvedByParticipantId);
        }
        pushNotifications(chatConversation, persisted, bot, Collections.emptySet(), exclusions);

        return toDto(persisted, chatConversation);
    }

    /**
     * Keep conversation ordering/preview in sync with the latest message.
     */
    private void updateConversationMetadata(ChatConversation conversation, ChatMessage message,
            ChatConversationParticipant author) {
        try {
            conversation.setLastMessageAt(message.getSentAt());
            conversation.setLastMessageText(message.getChatMessageText());
            conversation.setLastMessageSenderId(author.getParticipantId());
            conversation.setLastMessageSenderName(author.getParticipantName());
            conversation.setTotalMessages(
                    (conversation.getTotalMessages() == null ? 0L : conversation.getTotalMessages()) + 1L);
            conversation.setLastModifiedAt(new Timestamp(System.currentTimeMillis()));
            chatConversationRepo.save(conversation);
        } catch (Exception e) {
            log.warn("Failed to update conversation metadata after send", e);
        }
    }

    /**
     * Push a chat notification to every participant's private queue so it surfaces in the header
     * notification bell in real time. Bots, the author and {@code excludedParticipantIds} never
     * receive one.
     */
    private void pushNotifications(ChatConversation conversation, ChatMessage message,
            ChatConversationParticipant author, Set<Long> mentionedParticipantIds,
            Set<Long> excludedParticipantIds) {
        try {
            String senderName = author.getParticipantName();
            boolean fromBot = botParticipantService.isBot(author);
            String senderLabel = fromBot ? BotParticipantService.BOT_NAME
                    : (senderName != null ? senderName : "A participant");
            String body = message.getChatMessageText() != null ? message.getChatMessageText() : "Sent a message";
            for (ChatConversationParticipant participant : conversation.getChatConversationParticipants()) {
                if (participant.getParticipantId().equals(author.getParticipantId())) {
                    continue;
                }
                if (botParticipantService.isBot(participant)) {
                    continue;
                }
                if (excludedParticipantIds != null
                        && excludedParticipantIds.contains(participant.getParticipantId())) {
                    continue;
                }
                // Blocked participants never receive notifications.
                if (Boolean.TRUE.equals(participant.getIsBlocked())) {
                    continue;
                }
                boolean mentioned = mentionedParticipantIds != null
                        && mentionedParticipantIds.contains(participant.getParticipantId());
                // Mentions intentionally bypass mute; ordinary messages do not.
                if (!mentioned && Boolean.TRUE.equals(participant.getIsMuted())) {
                    continue;
                }
                Long participantOrgId = participant.getOrgId() != null ? participant.getOrgId() : conversation.getOrgId();
                String principalName = StompPrincipalNames.of(participant.getParticipantId(), participantOrgId);
                Map<String, Object> notification = new HashMap<>();
                notification.put("notificationId", message.getChatMessageId());
                notification.put("eventId", (mentioned ? "chat-mention-" : "chat-") + message.getChatMessageId());
                notification.put("eventType", mentioned ? "CHAT_MENTION" : "CHAT_MESSAGE");
                notification.put("entityType", "CHAT");
                notification.put("entityId", conversation.getChatConversationId());
                notification.put("entityRef", String.valueOf(conversation.getChatConversationId()));
                notification.put("title", mentioned
                        ? senderLabel + " mentioned you"
                        : (fromBot ? "NexusBuddy replied" : "New message from " + senderLabel));
                notification.put("body", body);
                notification.put("severity", mentioned ? "WARNING" : "INFO");
                notification.put("targetOrgId", participantOrgId);
                Map<String, Object> facts = new HashMap<>();
                facts.put("conversationId", conversation.getChatConversationId());
                if (fromBot) {
                    facts.put("authorParticipantId", BotParticipantService.BOT_PARTICIPANT_ID);
                }
                if (mentioned) {
                    facts.put("mentioned", Boolean.TRUE);
                }
                notification.put("facts", facts);
                notification.put("createdAt", message.getSentAt() != null ? message.getSentAt().toInstant().toString()
                        : java.time.Instant.now().toString());

                Map<String, Object> push = new HashMap<>();
                push.put("type", "MESSAGE");
                push.put("message", notification);

                messagingTemplate.convertAndSendToUser(principalName, "/queue/nexus/notifications", push);
            }
        } catch (Exception e) {
            log.warn("Failed to push chat notifications", e);
        }
    }

    /**
     * Detect a mention of the assistant and queue a private answer.
     *
     * <p>A mention is either an explicit mention of the reserved bot participant id or the literal
     * {@code @NexusBuddy} in the text, so it works in direct chats too.
     */
    private void publishBotMention(ChatConversation conversation, ChatConversationParticipant author,
            ChatMessage questionMessage, ChatMessageRequestDto message, ChatIdentity identity,
            Long actingOrgId) {
        if (botParticipantService.isBot(author)) {
            return;
        }
        boolean mentioned = false;
        if (message.getMentionedParticipantIds() != null
                && message.getMentionedParticipantIds().contains(BotParticipantService.BOT_PARTICIPANT_ID)) {
            mentioned = true;
        }
        String text = message.getChatMessageText();
        if (!mentioned && text != null) {
            String lower = text.toLowerCase(Locale.ROOT);
            mentioned = lower.contains("@nexusbuddy") || lower.contains("@nexus buddy");
        }
        if (!mentioned || text == null || text.isBlank()) {
            return;
        }

        String question = text.replaceAll("(?i)@nexus\\s?buddy", "").trim();
        if (question.isBlank()) {
            question = text.trim();
        }

        // The answer is scoped to the organisation the asker is acting in.
        Long askerOrgId = actingOrgId != null ? actingOrgId
                : (identity.orgId() != null ? identity.orgId()
                        : (author.getOrgId() != null ? author.getOrgId() : conversation.getOrgId()));

        // Private delivery must use the same composite principal name the WebSocket
        // CONNECT established, i.e. the organisation baked into the token, not the
        // participant row. A mismatch silently matches no session and the draft is lost.
        Long principalOrgId = identity.orgId() != null ? identity.orgId() : askerOrgId;

        eventPublisher.publishEvent(new BotMentionEvent(
                conversation.getChatConversationId(),
                questionMessage != null ? questionMessage.getChatMessageId() : null,
                author.getParticipantId(),
                askerOrgId,
                StompPrincipalNames.of(author.getParticipantId(), principalOrgId),
                question));
    }

    private ConversationMessagesDto toDto(ChatMessage chatMessage, ChatConversation conversation) {
        ConversationMessagesDto dto = modelMapper.map(chatMessage, ConversationMessagesDto.class);
        ChatConversationParticipant sender = chatMessage.getChatConversationParticipant();
        if (sender != null) {
            dto.setChatConversationParticipant(participantInfo(sender));
        }
        dto.setChatConversationId(conversation.getChatConversationId());
        return dto;
    }

    private ConversationMessagesDto.ParticipantInfo participantInfo(ChatConversationParticipant participant) {
        ConversationMessagesDto.ParticipantInfo info = new ConversationMessagesDto.ParticipantInfo();
        info.setParticipantId(participant.getParticipantId());
        info.setParticipantName(participant.getParticipantName());
        info.setParticipantEmail(participant.getParticipantEmail());
        info.setParticipantAvatar(participant.getParticipantAvatar());
        info.setChatParticipantType(participant.getChatParticipantType());
        info.setOrgId(participant.getOrgId());
        info.setOrgName(participant.getOrgName());
        info.setOrgType(participant.getOrgType());
        return info;
    }
}
