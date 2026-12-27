package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.NewChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Wrapper endpoints for new Chat Management System (v2) Acts as gateway for chat operations with
 * authentication and authorization checks. All requests are routed through IAM gateway before
 * reaching CMS microservice. The caller's bearer token is forwarded downstream unchanged.
 */
@RestController
@RequestMapping("/iam/chat/v2")
@RequiredArgsConstructor
public class NewChatController {

    private final NewChatService newChatService;

    /**
     * Create a new conversation (DIRECT or GROUP)
     */
    @PostMapping(value = "/conversation", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createConversation(
            @RequestPart(value = "chatConversationAvatar", required = false) MultipartFile avatar,
            @RequestPart("request") String request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.createConversation(request, avatar, authToken);
    }

    /**
     * Get all conversations for a participant (inbox view)
     */
    @GetMapping("/conversations/{participantId}")
    public ResponseEntity<?> getConversations(
            @RequestParam Long orgId,
            @PathVariable Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.getConversations(participantId, orgId, authToken);
    }

    /**
     * Get full conversation details with participants and attachments
     */
    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<?> getConversationDetails(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.getConversationDetails(conversationId, participantId, orgId, authToken);
    }

    /**
     * Update conversation details (name, description, avatar)
     */
    @PutMapping("/conversation")
    public ResponseEntity<?> updateConversation(
            @RequestParam Long orgId,
            @RequestPart("request") String request,
            @RequestPart(value = "chatConversationAvatar", required = false) MultipartFile avatar,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.updateConversation(request, avatar, participantId, orgId, authToken);
    }

    /**
     * Mark conversation as viewed (update lastRead timestamp)
     */
    @PostMapping("/view")
    public ResponseEntity<?> markConversationAsViewed(
            @RequestParam Long orgId,
            @RequestParam Long participantId,
            @RequestParam Long conversationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.markConversationAsViewed(participantId, conversationId, orgId, authToken);
    }

    /**
     * Send a text message via REST API
     */
    @PostMapping(value = "/message", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> sendMessage(
            @RequestParam Long orgId,
            @RequestPart("message") String request,
            @RequestPart(required = false) List<MultipartFile> files,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.sendMessage(request, files, participantId, orgId, authToken);
    }

    /**
     * Upload multimedia files (images, videos, documents)
     */
    @PostMapping("/message/multimedia")
    public ResponseEntity<?> uploadMultimedia(
            @RequestParam Long orgId,
            @RequestParam("files") MultipartFile[] files,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.uploadMultimedia(files, participantId, orgId, authToken);
    }

    /**
     * Edit an existing message
     */
    @PutMapping("/message")
    public ResponseEntity<?> editMessage(
            @RequestParam Long orgId,
            @RequestBody String request,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.editMessage(request, participantId, orgId, authToken);
    }

    /**
     * Get conversation messages with cursor-based pagination
     */
    @GetMapping("/conversation/messages")
    public ResponseEntity<?> getConversationMessages(
            @RequestParam Long orgId,
            @RequestParam Long conversationId,
            @RequestParam Long participantId,
            @RequestParam(required = false) Long beforeId,
            @RequestParam(defaultValue = "50") Long limit,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.getConversationMessages(
                conversationId, participantId, beforeId, limit, orgId, authToken);
    }

    @GetMapping("/presence/batch")
    public ResponseEntity<?> getPresenceStatuses(
            @RequestParam java.util.List<Long> userIds,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.getPresenceStatuses(userIds, authToken);
    }

    @PostMapping("/conversation/{conversationId}/participants")
    public ResponseEntity<?> addParticipants(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestBody String request,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.addParticipants(conversationId, request, participantId, orgId, authToken);
    }

    @DeleteMapping("/conversation/{conversationId}/participants/{participantIdToRemove}")
    public ResponseEntity<?> removeParticipant(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @PathVariable Long participantIdToRemove,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.removeParticipant(
                conversationId, participantIdToRemove, participantId, orgId, authToken);
    }

    @PutMapping("/conversation/{conversationId}/participants/{participantId}/admin")
    public ResponseEntity<?> setAdmin(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @PathVariable Long participantId,
            @RequestParam Long adminId,
            @RequestParam boolean isAdmin,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.setAdmin(
                conversationId, participantId, adminId, isAdmin, orgId, authToken);
    }

    @DeleteMapping("/conversation/{conversationId}")
    public ResponseEntity<?> deleteConversation(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.deleteConversation(conversationId, participantId, orgId, authToken);
    }

    @PostMapping("/conversation/{conversationId}/clear")
    public ResponseEntity<?> clearChatForSelf(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.clearChatForSelf(conversationId, participantId, orgId, authToken);
    }

    @GetMapping("/conversation/{conversationId}/download")
    public ResponseEntity<?> downloadChat(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.downloadChat(conversationId, participantId, orgId, authToken);
    }

    @GetMapping("/conversation/{conversationId}/search")
    public ResponseEntity<?> searchMessages(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam String query,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.searchMessages(conversationId, participantId, query, orgId, authToken);
    }

    /**
     * Fetch Open Graph link preview metadata for a URL
     */
    @GetMapping("/link-preview")
    public ResponseEntity<?> getLinkPreview(
            @RequestParam String url,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.getLinkPreview(url, authToken);
    }

    @DeleteMapping("/message/{messageId}")
    public ResponseEntity<?> deleteMessage(
            @RequestParam(required = false, defaultValue = "true") boolean deleteForEveryone,
            @PathVariable Long messageId,
            @RequestParam Long participantId,
            @RequestParam Long orgId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.deleteMessage(
                messageId, participantId, orgId, deleteForEveryone, authToken);
    }

    @PostMapping("/message/{messageId}/pin")
    public ResponseEntity<?> pinMessage(
            @RequestParam Long orgId,
            @PathVariable Long messageId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.pinMessage(messageId, participantId, orgId, authToken);
    }

    @PostMapping("/message/{messageId}/unpin")
    public ResponseEntity<?> unpinMessage(
            @RequestParam Long orgId,
            @PathVariable Long messageId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.unpinMessage(messageId, participantId, orgId, authToken);
    }

    @GetMapping("/conversation/{conversationId}/pinned")
    public ResponseEntity<?> getPinnedMessage(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.getPinnedMessage(conversationId, participantId, orgId, authToken);
    }

    @PostMapping("/message/reply")
    public ResponseEntity<?> sendMessageWithReply(
            @RequestParam(required = false) Long repliedToMessageId,
            @RequestParam Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId,
            @RequestParam String content,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.sendMessageWithReply(
                conversationId, participantId, orgId, content, repliedToMessageId, authToken);
    }

    @PostMapping("/conversation/{conversationId}/block")
    public ResponseEntity<?> blockConversation(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.blockConversation(conversationId, participantId, orgId, authToken);
    }

    @PostMapping("/conversation/{conversationId}/unblock")
    public ResponseEntity<?> unblockConversation(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.unblockConversation(conversationId, participantId, orgId, authToken);
    }

    @PostMapping("/conversation/{conversationId}/mute")
    public ResponseEntity<?> muteConversation(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.muteConversation(conversationId, participantId, orgId, authToken);
    }

    @PostMapping("/conversation/{conversationId}/unmute")
    public ResponseEntity<?> unmuteConversation(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.unmuteConversation(conversationId, participantId, orgId, authToken);
    }

    @PostMapping("/conversation/{conversationId}/exit")
    public ResponseEntity<?> exitGroup(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.exitGroup(conversationId, participantId, orgId, authToken);
    }

    // ---------------------------------------------------------------------
    // Assistant drafts
    // ---------------------------------------------------------------------

    @GetMapping("/conversation/{conversationId}/bot-drafts")
    public ResponseEntity<?> getBotDrafts(
            @RequestParam Long orgId,
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.getBotDrafts(conversationId, participantId, orgId, authToken);
    }

    @PutMapping("/bot-drafts/{draftId}")
    public ResponseEntity<?> reviseBotDraft(
            @RequestParam Long orgId,
            @PathVariable Long draftId,
            @RequestParam Long participantId,
            @RequestBody String request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.reviseBotDraft(draftId, request, participantId, orgId, authToken);
    }

    @PostMapping("/bot-drafts/{draftId}/approve")
    public ResponseEntity<?> approveBotDraft(
            @RequestParam Long orgId,
            @PathVariable Long draftId,
            @RequestParam Long participantId,
            @RequestBody(required = false) String request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.approveBotDraft(draftId, request, participantId, orgId, authToken);
    }

    @DeleteMapping("/bot-drafts/{draftId}")
    public ResponseEntity<?> discardBotDraft(
            @RequestParam Long orgId,
            @PathVariable Long draftId,
            @RequestParam Long participantId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return newChatService.discardBotDraft(draftId, participantId, orgId, authToken);
    }
}
