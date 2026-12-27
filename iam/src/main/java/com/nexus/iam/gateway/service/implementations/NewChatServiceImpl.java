package com.nexus.iam.gateway.service.implementations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.iam.gateway.service.interfaces.NewChatService;
import com.nexus.iam.properties.CmsWebConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of NewChatService Wraps calls to CMS Chat microservice (v2). The caller's bearer
 * token is forwarded unchanged and downstream responses are returned as-is.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NewChatServiceImpl implements NewChatService {

    private final RestService restService;
    private final WebConstants webConstants;
    private final CmsWebConstants cms;
    private final CommonUtils commonUtils;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ResponseEntity<?> createConversation(
            String request, MultipartFile avatar, String authToken) {
        log.debug(
                "Creating conversation, avatar={}", avatar != null ? avatar.getOriginalFilename() : "null");

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2Conversation());

        return restService.iamRestCall(
                builder.toUriString(),
                request,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.POST,
                null);
    }

    @Override
    public ResponseEntity<?> getConversations(Long participantId, Long orgId, String authToken) {
        log.debug("Fetching conversations for participantId: {}, orgId: {}", participantId, orgId);

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(
                                        cms.getCmsChatV2ConversationsByParticipantId(), participantId))
                        .queryParam("orgId", orgId);

        return restService.iamRestCall(
                builder.toUriString(),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.GET,
                participantId);
    }

    @Override
    public ResponseEntity<?> getConversationDetails(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        log.debug(
                "Fetching conversation details for conversationId: {}, participantId: {}, orgId: {}",
                conversationId,
                participantId,
                orgId);

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(
                                        cms.getCmsChatV2ConversationByConversationId(), conversationId))
                        .queryParam("participantId", participantId)
                        .queryParam("orgId", orgId);

        return restService.iamRestCall(
                builder.toUriString(),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.GET,
                participantId);
    }

    @Override
    public ResponseEntity<?> updateConversation(
            String request, MultipartFile avatar, Long participantId, Long orgId, String authToken) {
        log.debug("Updating conversation for participantId: {}, orgId: {}", participantId, orgId);

        Map<String, Object> payload = new HashMap<>();
        payload.put("request", request);
        if (avatar != null) {
            payload.put("chatConversationAvatar", avatar);
        }

        return restService.iamRestCall(
                cms.getCmsChatV2Conversation(),
                payload,
                commonUtils.buildMultipartHeaders(authToken),
                HttpMethod.PUT,
                participantId);
    }

    @Override
    public ResponseEntity<?> markConversationAsViewed(
            Long participantId, Long conversationId, Long orgId, String authToken) {
        log.debug(
                "Marking conversation as viewed - participantId: {}, conversationId: {}, orgId: {}",
                participantId,
                conversationId,
                orgId);

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2View())
                        .queryParam("participantId", participantId)
                        .queryParam("conversationId", conversationId);

        return restService.iamRestCall(
                builder.toUriString(),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.POST,
                participantId);
    }

    @Override
    public ResponseEntity<?> sendMessage(
            Object request, List<MultipartFile> files, Long participantId, Long orgId, String authToken) {
        log.debug("Sending message from participantId: {}, orgId: {}", participantId, orgId);

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2Message())
                        .queryParam("participantId", participantId)
                        .queryParam("orgId", orgId);

        Map<String, Object> payload = new HashMap<>();
        payload.put("message", normalizeMessage(request));

        if (files != null && !files.isEmpty()) {
            payload.put("files", files);
        }

        return restService.iamRestCall(
                builder.toUriString(),
                payload,
                commonUtils.buildMultipartHeaders(authToken),
                HttpMethod.POST,
                participantId,
                true); // forceMultipart: CMS message endpoint requires multipart/form-data even for text-only messages
    }

    @Override
    public ResponseEntity<?> uploadMultimedia(
            MultipartFile[] files, Long participantId, Long orgId, String authToken) {
        log.debug(
                "Uploading {} multimedia files for participantId: {}, orgId: {}",
                files != null ? files.length : 0,
                participantId,
                orgId);

        if (files == null || files.length == 0) {
            return ResponseEntity.badRequest().body("No files provided for upload");
        }

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2MessageMultimedia())
                        .queryParam("participantId", participantId)
                        .queryParam("orgId", orgId);

        Map<String, Object> payload = new HashMap<>();
        for (int i = 0; i < files.length; i++) {
            payload.put("files", files[i]);
        }

        return restService.iamRestCall(
                builder.toUriString(),
                payload,
                commonUtils.buildMultipartHeaders(authToken),
                HttpMethod.POST,
                participantId);
    }

    @Override
    public ResponseEntity<?> editMessage(
            String request, Long participantId, Long orgId, String authToken) {
        log.debug("Editing message from participantId: {}, orgId: {}", participantId, orgId);

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2Message())
                        .queryParam("participantId", participantId)
                        .queryParam("orgId", orgId);

        return restService.iamRestCall(
                builder.toUriString(),
                request,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.PUT,
                participantId);
    }

    @Override
    public ResponseEntity<?> getConversationMessages(
            Long conversationId,
            Long participantId,
            Long beforeId,
            Long limit,
            Long orgId,
            String authToken) {
        log.debug(
                "Fetching messages for conversationId: {}, participantId: {}, beforeId: {}, limit: {}",
                conversationId,
                participantId,
                beforeId,
                limit);

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2ConversationMessages())
                        .queryParam("conversationId", conversationId)
                        .queryParam("participantId", participantId)
                        .queryParam("limit", limit != null ? limit : 50)
                        .queryParam("orgId", orgId);

        if (beforeId != null) {
            builder.queryParam("beforeId", beforeId);
        }

        return restService.iamRestCall(
                builder.toUriString(),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.GET,
                participantId);
    }

    @Override
    public ResponseEntity<?> getPresenceStatuses(java.util.List<Long> userIds, String authToken) {
        log.debug("Fetching presence statuses for {} userIds", userIds != null ? userIds.size() : 0);

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2PresenceBatch());

        for (Long userId : userIds) {
            builder.queryParam("userIds", userId);
        }

        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> addParticipants(
            Long conversationId, String request, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms.getCmsChatV2ConversationByConversationIdParticipants(), conversationId);
        return restService.iamRestCall(
                url, request, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> removeParticipant(
            Long conversationId,
            Long participantIdToRemove,
            Long participantId,
            Long orgId,
            String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms.getCmsChatV2ConversationByConversationIdParticipantsByParticipantIdToRemove(),
                        conversationId,
                        participantIdToRemove);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, participantId);
    }

    @Override
    public ResponseEntity<?> setAdmin(
            Long conversationId,
            Long participantId,
            Long adminId,
            boolean isAdmin,
            Long orgId,
            String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdParticipantsByParticipantIdAdminAdminIdByAdminIdIsAdminByIsAdmin(),
                        conversationId,
                        participantId,
                        adminId,
                        isAdmin);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.PUT, adminId);
    }

    @Override
    public ResponseEntity<?> deleteConversation(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms.getCmsChatV2ConversationByConversationIdParticipantIdByParticipantId(),
                        conversationId,
                        participantId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, participantId);
    }

    @Override
    public ResponseEntity<?> clearChatForSelf(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms.getCmsChatV2ConversationByConversationIdClearParticipantIdByParticipantId(),
                        conversationId,
                        participantId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> downloadChat(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms.getCmsChatV2ConversationByConversationIdDownloadParticipantIdByParticipantId(),
                        conversationId,
                        participantId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, participantId);
    }

    @Override
    public ResponseEntity<?> searchMessages(
            Long conversationId, Long participantId, String query, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdSearchParticipantIdByParticipantIdQueryById(),
                        conversationId,
                        participantId,
                        java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8));
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, participantId);
    }

    @Override
    public ResponseEntity<?> deleteMessage(
            Long messageId, Long participantId, Long orgId, boolean deleteForEveryone, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2MessageByMessageIdParticipantIdByParticipantIdOrgIdByOrgIdDeleteForEveryoneByDeleteForEveryone(),
                        messageId,
                        participantId,
                        orgId,
                        deleteForEveryone);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, participantId);
    }

    @Override
    public ResponseEntity<?> pinMessage(
            Long messageId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms.getCmsChatV2MessageByMessageIdPinParticipantIdByParticipantIdOrgIdByOrgId(),
                        messageId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> unpinMessage(
            Long messageId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms.getCmsChatV2MessageByMessageIdUnpinParticipantIdByParticipantIdOrgIdByOrgId(),
                        messageId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> getPinnedMessage(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdPinnedParticipantIdByParticipantIdOrgIdByOrgId(),
                        conversationId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, participantId);
    }

    @Override
    public ResponseEntity<?> sendMessageWithReply(
            Long conversationId,
            Long participantId,
            Long orgId,
            String content,
            Long repliedToMessageId,
            String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2MessageReplyConversationIdByConversationIdParticipantIdByParticipantIdOrgIdByOrgId(),
                        conversationId,
                        participantId,
                        orgId);
        if (repliedToMessageId != null) {
            url += "&repliedToMessageId=" + repliedToMessageId;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("content", content);

        return restService.iamRestCall(
                url, payload, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> blockConversation(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdBlockParticipantIdByParticipantIdOrgIdByOrgId(),
                        conversationId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> unblockConversation(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdUnblockParticipantIdByParticipantIdOrgIdByOrgId(),
                        conversationId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> muteConversation(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdMuteParticipantIdByParticipantIdOrgIdByOrgId(),
                        conversationId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> unmuteConversation(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdUnmuteParticipantIdByParticipantIdOrgIdByOrgId(),
                        conversationId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> exitGroup(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        cms
                                .getCmsChatV2ConversationByConversationIdExitParticipantIdByParticipantIdOrgIdByOrgId(),
                        conversationId,
                        participantId,
                        orgId);
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    // ---------------------------------------------------------------------
    // Assistant drafts. These are pass-throughs on the existing chat surface
    // (no new wrapper class); CMS resolves the asker from the forwarded token.
    // ---------------------------------------------------------------------

    @Override
    public ResponseEntity<?> getBotDrafts(
            Long conversationId, Long participantId, Long orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2Conversation())
                        .path("/{conversationId}/bot-drafts")
                        .queryParam("orgId", orgId)
                        .buildAndExpand(conversationId)
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, participantId);
    }

    @Override
    public ResponseEntity<?> reviseBotDraft(
            Long draftId, String request, Long participantId, Long orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2())
                        .path("/bot-drafts/{draftId}")
                        .queryParam("orgId", orgId)
                        .buildAndExpand(draftId)
                        .toUriString();
        return restService.iamRestCall(
                url,
                normalizeMessage(request),
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.PUT,
                participantId);
    }

    @Override
    public ResponseEntity<?> approveBotDraft(
            Long draftId, String request, Long participantId, Long orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2())
                        .path("/bot-drafts/{draftId}/approve")
                        .queryParam("orgId", orgId)
                        .buildAndExpand(draftId)
                        .toUriString();
        Object body = request != null && !request.isBlank() ? normalizeMessage(request) : null;
        return restService.iamRestCall(
                url, body, commonUtils.buildJsonHeaders(authToken), HttpMethod.POST, participantId);
    }

    @Override
    public ResponseEntity<?> discardBotDraft(
            Long draftId, Long participantId, Long orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(cms.getCmsChatV2())
                        .path("/bot-drafts/{draftId}")
                        .queryParam("orgId", orgId)
                        .buildAndExpand(draftId)
                        .toUriString();
        return restService.iamRestCall(
                url, null, commonUtils.buildJsonHeaders(authToken), HttpMethod.DELETE, participantId);
    }

    @Override
    public ResponseEntity<?> getLinkPreview(String url, String authToken) {
        log.debug("Fetching link preview for URL: {}", url);
        try {
            org.jsoup.nodes.Document doc =
                    org.jsoup.Jsoup.connect(url)
                            .userAgent(
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36")
                            .timeout(10000)
                            .ignoreHttpErrors(true)
                            .get();

            String title = doc.select("meta[property=og:title]").attr("content");
            if (title.isEmpty()) {
                title = doc.title();
            }

            String description =
                    doc.select("meta[property=og:description]").attr("content");
            if (description.isEmpty()) {
                description = doc.select("meta[name=description]").attr("content");
            }

            String image = doc.select("meta[property=og:image]").attr("content");
            if (image.isEmpty()) {
                image = doc.select("meta[name=twitter:image]").attr("content");
            }

            String siteName = doc.select("meta[property=og:site_name]").attr("content");

            Map<String, Object> preview = new HashMap<>();
            preview.put("url", url);
            preview.put("title", title.isEmpty() ? null : title);
            preview.put("description", description.isEmpty() ? null : description);
            preview.put("image", image.isEmpty() ? null : image);
            preview.put("siteName", siteName.isEmpty() ? null : siteName);
            preview.put("fetchedAt", java.time.Instant.now().toString());

            return ResponseEntity.ok(preview);
        } catch (Exception e) {
            log.warn("Failed to fetch link preview for URL: {}", url, e);
            Map<String, Object> preview = new HashMap<>();
            preview.put("url", url);
            preview.put("title", null);
            preview.put("description", null);
            preview.put("image", null);
            preview.put("siteName", null);
            preview.put("fetchedAt", java.time.Instant.now().toString());
            return ResponseEntity.ok(preview);
        }
    }

    /**
     * Normalize the message body: when the caller supplies a JSON string, parse it so the CMS
     * receives an object instead of a double-encoded string. Parsing failures fall back to the
     * original value.
     */
    private Object normalizeMessage(Object request) {
        if (!(request instanceof String)) {
            return request;
        }
        try {
            return objectMapper.readTree((String) request);
        } catch (Exception e) {
            log.warn(
                    "[SEND_MESSAGE] Failed to parse message JSON, sending as string: {}", e.getMessage());
            return request;
        }
    }
}
