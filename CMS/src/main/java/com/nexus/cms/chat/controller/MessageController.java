package com.nexus.cms.chat.controller;

import com.nexus.cms.chat.model.ChatMessageRequestDto;
import com.nexus.cms.chat.model.ConversationMessagesDto;
import com.nexus.cms.chat.model.MessageSentEventDto;
import com.nexus.cms.chat.security.ChatIdentity;
import com.nexus.cms.chat.security.ChatIdentityService;
import com.nexus.cms.chat.service.interfaces.ChatMessageProducerService;
import com.nexus.cms.chat.service.interfaces.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.security.Principal;

@RestController
@RequestMapping("/cms/chat/v2/message")
@RequiredArgsConstructor
@Slf4j
public class MessageController {
    private final MessageService messageService;
    private final ChatMessageProducerService chatMessageProducerService;
    private final ChatIdentityService chatIdentityService;

    @PostMapping(value = {"", "/"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> sendMessage(@RequestPart @Valid ChatMessageRequestDto message,
            @RequestPart(required = false) List<MultipartFile> files,
            @RequestParam(required = false) Long orgId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            Principal principal) {
        ChatIdentity identity = chatIdentityService.requireFromAuthorizationOrPrincipal(authorization, principal);
        ResponseEntity<?> response = messageService.sendMessage(message, files, identity, orgId);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() instanceof ConversationMessagesDto body) {
            try {
                chatMessageProducerService.publishMessageSent(MessageSentEventDto.builder()
                        .messageId(body.getChatMessageId())
                        .conversationId(body.getChatConversationId())
                        .participantId(body.getChatConversationParticipant() != null ? body.getChatConversationParticipant().getParticipantId() : identity.userId())
                        .message(body)
                        .build());
            } catch (Exception e) {
                log.warn("Failed to publish message sent event", e);
            }
        }
        return response;
    }

    @PostMapping(value = "/multimedia", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> sendMultimedia(
            @RequestPart List<MultipartFile> files,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            Principal principal) {
        ChatIdentity identity = chatIdentityService.requireFromAuthorizationOrPrincipal(authorization, principal);
        return messageService.sendMultimediaMessage(files, identity);
    }

    @PutMapping(value = {"", "/"})
    public ResponseEntity<?> editMessage(@RequestBody @Valid ChatMessageRequestDto message,
            @RequestParam(required = false) Long orgId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            Principal principal) {
        ChatIdentity identity = chatIdentityService.requireFromAuthorizationOrPrincipal(authorization, principal);
        return messageService.editMessage(message, identity, orgId);
    }
}
