package com.nexus.cms.chat.enums;

/**
 * Participant kinds in a chat conversation.
 *
 * <p>{@link #BOT} is the in-conversation assistant. It owns the reserved participant id
 * {@code -1}, has no IAM user and must never receive notifications, typing indicators or message
 * status rows.
 */
public enum ChatParticipantType {
    MEMBER,
    ADMIN,
    BOT
}
