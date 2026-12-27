package com.nexus.cms.chat.repositories;

import com.nexus.cms.chat.entities.ChatBotDraft;
import com.nexus.cms.chat.enums.BotDraftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatBotDraftRepo extends JpaRepository<ChatBotDraft, Long> {

    Optional<ChatBotDraft> findByBotDraftIdAndAskedByParticipantId(Long botDraftId, Long askedByParticipantId);

    List<ChatBotDraft> findByChatConversationIdAndAskedByParticipantIdAndStatusOrderByCreatedAtDesc(
            Long chatConversationId, Long askedByParticipantId, BotDraftStatus status);

    boolean existsByChatConversationIdAndClientMessageId(Long chatConversationId, String clientMessageId);

    List<ChatBotDraft> findByAskedByParticipantIdAndStatus(Long askedByParticipantId, BotDraftStatus status);
}
