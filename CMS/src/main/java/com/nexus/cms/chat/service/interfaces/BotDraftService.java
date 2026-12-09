package com.nexus.cms.chat.service.interfaces;

import com.nexus.cms.chat.event.BotMentionEvent;
import com.nexus.cms.chat.model.BotDraftDto;
import com.nexus.cms.chat.model.ConversationMessagesDto;
import com.nexus.cms.chat.security.ChatIdentity;

import java.util.List;

/**
 * Lifecycle of the assistant's private drafts.
 *
 * <p>Every operation is scoped to the person who asked: drafts are never readable by another
 * participant, and only the asker can publish one to the conversation.
 */
public interface BotDraftService {

    /** Persist a freshly generated answer as a pending draft. */
    BotDraftDto createDraft(BotMentionEvent event, String answer);

    /** Pending drafts for the asker in one conversation. */
    List<BotDraftDto> listPending(Long conversationId, ChatIdentity identity);

    /**
     * The asker's own pending draft, validated and ready to be regenerated.
     *
     * @throws org.springframework.web.server.ResponseStatusException when the draft is not the
     *         asker's, is no longer pending, or has expired
     */
    BotDraftDto getPendingForAsk(Long draftId, ChatIdentity identity, Long actingOrgId);

    /**
     * Replace the draft's answer with a newly generated one. The draft stays private and pending.
     */
    BotDraftDto updateAnswer(Long draftId, ChatIdentity identity, Long actingOrgId, String answer);

    /** Publish the draft (optionally corrected) as a bot message in the conversation. */
    ConversationMessagesDto approve(Long draftId, ChatIdentity identity, Long actingOrgId, String finalText);

    /** Drop the draft. The conversation is unaffected. */
    void discard(Long draftId, ChatIdentity identity, Long actingOrgId);
}
