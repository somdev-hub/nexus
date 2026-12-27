package com.nexus.iam.gateway.service.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service interface for new Chat Management System (v2) Defines contract for chat operations
 * wrapper methods. Every method receives the caller's bearer token and forwards it downstream.
 */
public interface NewChatService {

    /**
     * Create a new conversation (DIRECT or GROUP)
     */
    ResponseEntity<?> createConversation(String request, MultipartFile avatar, String authToken);

    /**
     * Get all conversations for a participant
     */
    ResponseEntity<?> getConversations(Long participantId, Long orgId, String authToken);

    /**
     * Get full conversation details with participants and attachments
     */
    ResponseEntity<?> getConversationDetails(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Update conversation details (name, description, avatar)
     */
    ResponseEntity<?> updateConversation(
            String request, MultipartFile avatar, Long participantId, Long orgId, String authToken);

    /**
     * Mark conversation as viewed (update lastRead timestamp)
     */
    ResponseEntity<?> markConversationAsViewed(
            Long participantId, Long conversationId, Long orgId, String authToken);

    /**
     * Send a text message via REST API
     */
    ResponseEntity<?> sendMessage(
            Object request, List<MultipartFile> files, Long participantId, Long orgId, String authToken);

    /**
     * Upload multimedia files (images, videos, documents)
     */
    ResponseEntity<?> uploadMultimedia(
            MultipartFile[] files, Long participantId, Long orgId, String authToken);

    /**
     * Edit an existing message
     */
    ResponseEntity<?> editMessage(String request, Long participantId, Long orgId, String authToken);

    /**
     * Get conversation messages with cursor-based pagination
     */
    ResponseEntity<?> getConversationMessages(
            Long conversationId,
            Long participantId,
            Long beforeId,
            Long limit,
            Long orgId,
            String authToken);

    /**
     * Get online/offline presence statuses for a batch of users.
     */
    ResponseEntity<?> getPresenceStatuses(java.util.List<Long> userIds, String authToken);

    ResponseEntity<?> addParticipants(
            Long conversationId, String request, Long participantId, Long orgId, String authToken);

    ResponseEntity<?> removeParticipant(
            Long conversationId,
            Long participantIdToRemove,
            Long participantId,
            Long orgId,
            String authToken);

    ResponseEntity<?> setAdmin(
            Long conversationId,
            Long participantId,
            Long adminId,
            boolean isAdmin,
            Long orgId,
            String authToken);

    ResponseEntity<?> deleteConversation(
            Long conversationId, Long participantId, Long orgId, String authToken);

    ResponseEntity<?> clearChatForSelf(
            Long conversationId, Long participantId, Long orgId, String authToken);

    ResponseEntity<?> downloadChat(
            Long conversationId, Long participantId, Long orgId, String authToken);

    ResponseEntity<?> searchMessages(
            Long conversationId, Long participantId, String query, Long orgId, String authToken);

    /**
     * Delete a message
     */
    ResponseEntity<?> deleteMessage(
            Long messageId, Long participantId, Long orgId, boolean deleteForEveryone, String authToken);

    /**
     * Pin a message
     */
    ResponseEntity<?> pinMessage(Long messageId, Long participantId, Long orgId, String authToken);

    /**
     * Unpin a message
     */
    ResponseEntity<?> unpinMessage(Long messageId, Long participantId, Long orgId, String authToken);

    /**
     * Get pinned message for a conversation
     */
    ResponseEntity<?> getPinnedMessage(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Send a message with optional reply reference
     */
    ResponseEntity<?> sendMessageWithReply(
            Long conversationId,
            Long participantId,
            Long orgId,
            String content,
            Long repliedToMessageId,
            String authToken);

    /**
     * Block a conversation
     */
    ResponseEntity<?> blockConversation(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Unblock a conversation
     */
    ResponseEntity<?> unblockConversation(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Mute a conversation
     */
    ResponseEntity<?> muteConversation(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Unmute a conversation
     */
    ResponseEntity<?> unmuteConversation(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Exit from a group conversation
     */
    ResponseEntity<?> exitGroup(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Pending assistant drafts for the caller in a conversation.
     */
    ResponseEntity<?> getBotDrafts(
            Long conversationId, Long participantId, Long orgId, String authToken);

    /**
     * Revise the caller's own assistant draft.
     */
    ResponseEntity<?> reviseBotDraft(
            Long draftId, String request, Long participantId, Long orgId, String authToken);

    /**
     * Publish the caller's own assistant draft to the conversation.
     */
    ResponseEntity<?> approveBotDraft(
            Long draftId, String request, Long participantId, Long orgId, String authToken);

    /**
     * Discard the caller's own assistant draft.
     */
    ResponseEntity<?> discardBotDraft(
            Long draftId, Long participantId, Long orgId, String authToken);

    /**
     * Fetch Open Graph link preview metadata for a URL
     */
    ResponseEntity<?> getLinkPreview(String url, String authToken);
}
