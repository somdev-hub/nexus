package com.nexus.iam.controller;

import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.nexus.iam.service.NewChatService;

import java.util.List;

/**
 * Wrapper endpoints for new Chat Management System (v2)
 * Acts as gateway for chat operations with authentication and authorization
 * checks
 * All requests are routed through IAM gateway before reaching CMS microservice
 */
@RestController
@RequestMapping("/iam/chat/v2")
@RequiredArgsConstructor
public class NewChatController {

    private final NewChatService newChatService;

    /**
     * Create a new conversation (DIRECT or GROUP)
     * 
     * @param request MultipartFile containing JSON request and optional
     *                avatar file
     * @return ResponseEntity with created conversation details
     */
    @PostMapping(value = "/conversation", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createConversation(
            @RequestPart("request") String request,
            @RequestPart(value = "chatConversationAvatar", required = false) MultipartFile avatar) {
        return newChatService.createConversation(request, avatar);
    }

    /**
     * Get all conversations for a participant (inbox view)
     * 
     * @param participantId Current participant ID
     * @param orgId         Organization ID
     * @return ResponseEntity with list of conversations
     */
    @GetMapping("/conversations/{participantId}")
    public ResponseEntity<?> getConversations(
            @PathVariable Long participantId,
            @RequestParam Long orgId) {
        return newChatService.getConversations(participantId, orgId);
    }

    /**
     * Get full conversation details with participants and attachments
     * 
     * @param conversationId Conversation ID
     * @param participantId  Current participant ID
     * @param orgId          Organization ID
     * @return ResponseEntity with conversation details
     */
    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<?> getConversationDetails(
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.getConversationDetails(conversationId, participantId, orgId);
    }

    /**
     * Update conversation details (name, description, avatar)
     * 
     * @param request       MultipartFile containing JSON request and optional new
     *                      avatar
     * @param participantId Current participant ID
     * @param orgId         Organization ID
     * @return ResponseEntity with updated conversation
     */
    @PutMapping("/conversation")
    public ResponseEntity<?> updateConversation(
            @RequestPart("request") String request,
            @RequestPart(value = "chatConversationAvatar", required = false) MultipartFile avatar,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.updateConversation(request, avatar, participantId, orgId);
    }

    /**
     * Mark conversation as viewed (update lastRead timestamp)
     * 
     * @param participantId  Current participant ID
     * @param conversationId Conversation ID to mark as viewed
     * @param orgId          Organization ID
     * @return ResponseEntity with status
     */
    @PostMapping("/view")
    public ResponseEntity<?> markConversationAsViewed(
            @RequestParam Long participantId,
            @RequestParam Long conversationId,
            @RequestParam Long orgId) {
        return newChatService.markConversationAsViewed(participantId, conversationId, orgId);
    }

    /**
     * Send a text message via REST API
     * 
     * @param request       MultipartFile containing JSON message data
     * @param participantId Current participant ID (sender)
     * @param orgId         Organization ID
     * @return ResponseEntity with sent message details
     */
    @PostMapping(value = "/message", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> sendMessage(
            @RequestPart("message") String request,
            @RequestPart(required = false) List<MultipartFile> files,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.sendMessage(request, files, participantId, orgId);
    }

    /**
     * Upload multimedia files (images, videos, documents)
     * Pre-upload media before including in message
     * 
     * @param files         Array of files to upload
     * @param participantId Current participant ID
     * @param orgId         Organization ID
     * @return ResponseEntity with attachment metadata list
     */
    @PostMapping("/message/multimedia")
    public ResponseEntity<?> uploadMultimedia(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.uploadMultimedia(files, participantId, orgId);
    }

    /**
     * Edit an existing message
     * 
     * @param request       JSON containing message ID and new text
     * @param participantId Current participant ID (message sender)
     * @param orgId         Organization ID
     * @return ResponseEntity with updated message details
     */
    @PutMapping("/message")
    public ResponseEntity<?> editMessage(
            @RequestBody String request,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.editMessage(request, participantId, orgId);
    }

    /**
     * Get conversation messages with cursor-based pagination
     * 
     * @param conversationId Conversation ID
     * @param participantId  Current participant ID
     * @param beforeId       Message ID cursor (for pagination)
     * @param limit          Number of messages to fetch (default: 50)
     * @param orgId          Organization ID
     * @return ResponseEntity with paginated messages
     */
    @GetMapping("/conversation/messages")
    public ResponseEntity<?> getConversationMessages(
            @RequestParam Long conversationId,
            @RequestParam Long participantId,
            @RequestParam(required = false) Long beforeId,
            @RequestParam(defaultValue = "50") Long limit,
            @RequestParam Long orgId) {
        return newChatService.getConversationMessages(conversationId, participantId, beforeId, limit, orgId);
    }

    @GetMapping("/presence/batch")
    public ResponseEntity<?> getPresenceStatuses(@RequestParam java.util.List<Long> userIds) {
        return newChatService.getPresenceStatuses(userIds);
    }

    @PostMapping("/conversation/{conversationId}/participants")
    public ResponseEntity<?> addParticipants(
            @PathVariable Long conversationId,
            @RequestBody String request,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.addParticipants(conversationId, request, participantId, orgId);
    }

    @DeleteMapping("/conversation/{conversationId}/participants/{participantIdToRemove}")
    public ResponseEntity<?> removeParticipant(
            @PathVariable Long conversationId,
            @PathVariable Long participantIdToRemove,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.removeParticipant(conversationId, participantIdToRemove, participantId, orgId);
    }

    @PutMapping("/conversation/{conversationId}/participants/{participantId}/admin")
    public ResponseEntity<?> setAdmin(
            @PathVariable Long conversationId,
            @PathVariable Long participantId,
            @RequestParam Long adminId,
            @RequestParam boolean isAdmin,
            @RequestParam Long orgId) {
        return newChatService.setAdmin(conversationId, participantId, adminId, isAdmin, orgId);
    }

    @DeleteMapping("/conversation/{conversationId}")
    public ResponseEntity<?> deleteConversation(@PathVariable Long conversationId, @RequestParam Long participantId, @RequestParam Long orgId) {
        return newChatService.deleteConversation(conversationId, participantId, orgId);
    }

    @PostMapping("/conversation/{conversationId}/clear")
    public ResponseEntity<?> clearChatForSelf(@PathVariable Long conversationId, @RequestParam Long participantId, @RequestParam Long orgId) {
        return newChatService.clearChatForSelf(conversationId, participantId, orgId);
    }

    @GetMapping("/conversation/{conversationId}/download")
    public ResponseEntity<?> downloadChat(@PathVariable Long conversationId, @RequestParam Long participantId, @RequestParam Long orgId) {
        return newChatService.downloadChat(conversationId, participantId, orgId);
    }

    @GetMapping("/conversation/{conversationId}/search")
    public ResponseEntity<?> searchMessages(@PathVariable Long conversationId, @RequestParam Long participantId, @RequestParam String query, @RequestParam Long orgId) {
        return newChatService.searchMessages(conversationId, participantId, query, orgId);
    }

    @DeleteMapping("/message/{messageId}")
    public ResponseEntity<?> deleteMessage(
            @PathVariable Long messageId,
            @RequestParam Long participantId,
            @RequestParam Long orgId,
            @RequestParam(required = false, defaultValue = "true") boolean deleteForEveryone) {
        return newChatService.deleteMessage(messageId, participantId, orgId, deleteForEveryone);
    }

    @PostMapping("/message/{messageId}/pin")
    public ResponseEntity<?> pinMessage(
            @PathVariable Long messageId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.pinMessage(messageId, participantId, orgId);
    }

    @PostMapping("/message/{messageId}/unpin")
    public ResponseEntity<?> unpinMessage(
            @PathVariable Long messageId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.unpinMessage(messageId, participantId, orgId);
    }

    @GetMapping("/conversation/{conversationId}/pinned")
    public ResponseEntity<?> getPinnedMessage(
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.getPinnedMessage(conversationId, participantId, orgId);
    }

    @PostMapping("/message/reply")
    public ResponseEntity<?> sendMessageWithReply(
            @RequestParam Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId,
            @RequestParam String content,
            @RequestParam(required = false) Long repliedToMessageId) {
        return newChatService.sendMessageWithReply(conversationId, participantId, orgId, content, repliedToMessageId);
    }

    @PostMapping("/conversation/{conversationId}/block")
    public ResponseEntity<?> blockConversation(
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.blockConversation(conversationId, participantId, orgId);
    }

    @PostMapping("/conversation/{conversationId}/unblock")
    public ResponseEntity<?> unblockConversation(
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.unblockConversation(conversationId, participantId, orgId);
    }

    @PostMapping("/conversation/{conversationId}/mute")
    public ResponseEntity<?> muteConversation(
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.muteConversation(conversationId, participantId, orgId);
    }

    @PostMapping("/conversation/{conversationId}/unmute")
    public ResponseEntity<?> unmuteConversation(
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.unmuteConversation(conversationId, participantId, orgId);
    }

    @PostMapping("/conversation/{conversationId}/exit")
    public ResponseEntity<?> exitGroup(
            @PathVariable Long conversationId,
            @RequestParam Long participantId,
            @RequestParam Long orgId) {
        return newChatService.exitGroup(conversationId, participantId, orgId);
    }
}
