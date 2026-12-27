package com.nexus.nexusbuddy.controller;

import com.nexus.nexusbuddy.payload.BotChatRequest;
import com.nexus.nexusbuddy.payload.BotChatResponse;
import com.nexus.nexusbuddy.service.interfaces.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Machine-to-machine entry point used by CMS when the bot is mentioned in a conversation.
 *
 * <p>Not reachable by end users: the security chain requires {@code ROLE_INTERNAL_SERVICE}, which
 * only the {@code nexus-internal} service account holds. The organization, its type and the actor
 * come from CMS, which has already checked them against the asking user's JWT.
 */
@RestController
@RequestMapping("/nexusbuddy/api/internal")
@RequiredArgsConstructor
public class InternalChatController {

    private final ChatService chatService;

    @PostMapping("/chat")
    public ResponseEntity<BotChatResponse> chat(@Valid @RequestBody BotChatRequest request) {
        return ResponseEntity.ok(chatService.chatForBot(request));
    }
}
