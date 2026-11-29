package com.nexus.cms.chat.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.nexus.cms.chat.enums.ChatParticipantCurrentStatus;
import com.nexus.cms.chat.enums.ChatParticipantStatus;
import com.nexus.cms.chat.enums.ChatParticipantType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.List;

@Data
@Entity
@Table(name = "t_chat_conversation_participants", schema = "cms", indexes = {
        @Index(name = "idx_chat_part_participant", columnList = "participant_id"),
        @Index(name = "idx_chat_part_conv", columnList = "chat_conversation_id")
})
public class ChatConversationParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chatConversationParticipantsId;

    private Long participantId;

    private String participantName;

    private String participantEmail;

    private String participantMob;

    private String participantRole;

    private String participantAvatar;

    private Boolean isChatCreator;

    @Enumerated(EnumType.STRING)
    private ChatParticipantType chatParticipantType;

    @CreationTimestamp
    private Timestamp joinedAt;

    private Timestamp lastSeenAt;

    @Enumerated(EnumType.STRING)
    private ChatParticipantStatus chatParticipantStatus;

    @Enumerated(EnumType.STRING)
    private ChatParticipantCurrentStatus chatParticipantCurrentStatus;

    @UpdateTimestamp
    private Timestamp updatedAt;

    private Boolean isActive;

    private Timestamp lastRead;

    private Long lastMessageId;

    // Inter-org support: track participant's organization
    @Column(name = "org_id")
    private Long orgId;

    @Column(name = "org_name")
    private String orgName;

    @Column(name = "org_type", length = 50)
    private String orgType; // RETAILER, SUPPLIER, LOGISTICS

    @Column(name = "is_admin")
    private Boolean isAdmin; // Group admin flag

    @Column(name = "is_blocked")
    private Boolean isBlocked = false; // User has blocked this conversation

    @Column(name = "is_muted")
    private Boolean isMuted = false; // User has muted notifications for this conversation

    @PrePersist
    public void prePersist() {
        this.isActive = true;
        if (this.isBlocked == null) {
            this.isBlocked = false;
        }
        if (this.isMuted == null) {
            this.isMuted = false;
        }
    }

    @PostLoad
    public void postLoad() {
        if (this.isBlocked == null) {
            this.isBlocked = false;
        }
        if (this.isMuted == null) {
            this.isMuted = false;
        }
    }

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonBackReference("conversation-participants")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_conversation_id", nullable = false)
    private ChatConversation chatConversation;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonBackReference("participant-messages")
    @OneToMany(mappedBy = "participant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ChatMessageIndividualStatus> chatMessageIndividualStatuses;
}