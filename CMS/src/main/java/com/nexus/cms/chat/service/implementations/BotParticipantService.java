package com.nexus.cms.chat.service.implementations;

import com.nexus.cms.chat.entities.ChatConversation;
import com.nexus.cms.chat.entities.ChatConversationParticipant;
import com.nexus.cms.chat.enums.ChatParticipantCurrentStatus;
import com.nexus.cms.chat.enums.ChatParticipantStatus;
import com.nexus.cms.chat.enums.ChatParticipantType;
import com.nexus.cms.chat.repositories.ChatConversationParticipantRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages the assistant's participant row.
 *
 * <p>The bot uses the reserved participant id {@link #BOT_PARTICIPANT_ID}. It has no IAM user, no
 * Keycloak account and no presence; it is created lazily, the first time it is mentioned, so
 * existing conversations, direct-chat validation and participant counts are untouched until then.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BotParticipantService {

    /** Reserved id shared by every service. Never a real Keycloak user. */
    public static final long BOT_PARTICIPANT_ID = -1L;
    public static final String BOT_NAME = "NexusBuddy";
    public static final String BOT_EMAIL = "nexusbuddy@bot.nexus";
    public static final String BOT_AVATAR = "/nexusbuddy-avatar.svg";

    private final ChatConversationParticipantRepo participantRepo;

    /**
     * Return the bot's participant row for a conversation, creating it if needed.
     *
     * @param conversation conversation loaded with its participants
     * @return the bot participant
     */
    @Transactional
    public ChatConversationParticipant ensureBotParticipant(ChatConversation conversation) {
        return conversation.getChatConversationParticipants().stream()
                .filter(this::isBot)
                .findFirst()
                .orElseGet(() -> createBotParticipant(conversation));
    }

    public boolean isBot(ChatConversationParticipant participant) {
        return participant != null
                && (ChatParticipantType.BOT.equals(participant.getChatParticipantType())
                || Long.valueOf(BOT_PARTICIPANT_ID).equals(participant.getParticipantId()));
    }

    private ChatConversationParticipant createBotParticipant(ChatConversation conversation) {
        ChatConversationParticipant bot = buildBotParticipant(conversation);
        ChatConversationParticipant saved = participantRepo.save(bot);
        conversation.getChatConversationParticipants().add(saved);
        log.info("Added bot participant to conversation {}", conversation.getChatConversationId());
        return saved;
    }

    /**
     * Build an unsaved assistant participant row for a conversation.
     *
     * @param conversation conversation the row belongs to, may be unsaved
     * @return a transient participant entity
     */
    public ChatConversationParticipant buildBotParticipant(ChatConversation conversation) {
        ChatConversationParticipant bot = new ChatConversationParticipant();
        bot.setParticipantId(BOT_PARTICIPANT_ID);
        bot.setParticipantName(BOT_NAME);
        bot.setParticipantEmail(BOT_EMAIL);
        bot.setParticipantAvatar(BOT_AVATAR);
        bot.setParticipantRole("ASSISTANT");
        bot.setChatParticipantType(ChatParticipantType.BOT);
        bot.setIsChatCreator(false);
        bot.setIsAdmin(false);
        bot.setChatParticipantStatus(ChatParticipantStatus.JOINED);
        bot.setChatParticipantCurrentStatus(ChatParticipantCurrentStatus.OFFLINE);
        bot.setIsActive(true);
        bot.setOrgId(conversation.getOrgId());
        bot.setOrgName(BOT_NAME);
        bot.setOrgType("BOT");
        bot.setChatConversation(conversation);
        return bot;
    }
}
