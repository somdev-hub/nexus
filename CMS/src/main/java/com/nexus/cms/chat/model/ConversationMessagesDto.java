package com.nexus.cms.chat.model;

import com.nexus.cms.chat.entities.ChatConversation;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.nexus.cms.chat.entities.ChatMessageAttachment;
import com.nexus.cms.chat.enums.ChatMessageStatus;
import com.nexus.cms.chat.enums.ChatMessageType;
import com.nexus.cms.chat.enums.ChatParticipantType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;

@Data
public class ConversationMessagesDto {
    private Long chatMessageId;
    private String chatMessageText;
    private ChatMessageType chatMessageType;
    private ChatMessageStatus chatMessageStatus;
    private Timestamp sentAt;
    private Timestamp deliveredAt;
    private Timestamp updatedAt;
    private Timestamp receivedAt;
    private List<ChatMessageAttachment> chatMessageAttachmentList;
    private List<MessageSeenBy> messageSeenByList;
    private ParticipantInfo chatConversationParticipant;
    private Long chatConversationId;
    @JsonProperty("isEdited")
    private Boolean isEdited;
    @JsonProperty("isPinned")
    private Boolean isPinned;
    private Timestamp pinnedAt;
    private Long pinnedBy;
    @JsonProperty("isDeleted")
    private Boolean isDeleted;
    @JsonProperty("deletedForEveryone")
    private Boolean deletedForEveryone;
    private Long repliedToMessageId;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ParticipantInfo {
        private Long participantId;
        private String participantName;
        private String participantEmail;
        private String participantAvatar;
        private ChatParticipantType chatParticipantType;
        private Long orgId;
        private String orgName;
        private String orgType;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MessageSeenBy {
        private Long participantId;
        private String participantName;
        private String participantAvatar;
    }
}
