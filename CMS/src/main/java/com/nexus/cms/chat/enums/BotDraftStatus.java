package com.nexus.cms.chat.enums;

/**
 * Lifecycle of a bot draft.
 *
 * <p>A draft is private to the person who asked. It only becomes a message when that person
 * approves it; discarding or expiring it leaves the conversation untouched.
 */
public enum BotDraftStatus {
    /** Waiting for the asker to review, optionally edit and approve. */
    PENDING,
    /** Published to the conversation as a bot message. */
    APPROVED,
    /** Discarded by the asker. Never visible to anyone else. */
    DISCARDED,
    /** Too old to approve. */
    EXPIRED
}
