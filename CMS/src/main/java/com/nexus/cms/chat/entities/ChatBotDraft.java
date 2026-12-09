package com.nexus.cms.chat.entities;

import com.nexus.cms.chat.enums.BotDraftStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

/**
 * A private answer produced by the in-conversation assistant.
 *
 * <p>Kept in its own table, deliberately separate from {@link ChatMessage}: every existing message
 * query, notification fan-out and conversation preview reads only {@code t_chat_messages}, so a
 * draft can never leak to the conversation by accident. It becomes a real message only on approval.
 */
@Entity
@Data
@Table(name = "t_chat_bot_draft", schema = "cms", indexes = {
        @Index(name = "idx_chat_bot_draft_conversation", columnList = "chat_conversation_id"),
        @Index(name = "idx_chat_bot_draft_asker", columnList = "asked_by_participant_id"),
        @Index(name = "idx_chat_bot_draft_status", columnList = "status")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_chat_bot_draft_client_message",
                columnNames = {"chat_conversation_id", "client_message_id"})
})
public class ChatBotDraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bot_draft_id")
    private Long botDraftId;

    @Column(name = "chat_conversation_id", nullable = false)
    private Long chatConversationId;

    /** The only participant allowed to read, revise, approve or discard this draft. */
    @Column(name = "asked_by_participant_id", nullable = false)
    private Long askedByParticipantId;

    /** Organisation the answer was scoped to when it was generated. */
    @Column(name = "asked_by_org_id")
    private Long askedByOrgId;

    @Column(name = "question", columnDefinition = "TEXT")
    private String question;

    /** Message that asked the question; the approved answer replies to it. */
    @Column(name = "question_message_id")
    private Long questionMessageId;

    @Column(name = "draft_text", columnDefinition = "TEXT")
    private String draftText;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private BotDraftStatus status = BotDraftStatus.PENDING;

    /** Idempotency key used when the draft is published: {@code botdraft:<id>}. */
    @Column(name = "client_message_id", length = 64)
    private String clientMessageId;

    @Column(name = "approved_message_id")
    private Long approvedMessageId;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Timestamp updatedAt;

    @Column(name = "approved_at")
    private Timestamp approvedAt;

    /** Drafts older than this can no longer be approved. */
    @Column(name = "expires_at")
    private Timestamp expiresAt;
}
