package com.nexus.iam.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Data
@Component
@PropertySource("classpath:application-urls.properties")
public class CmsWebConstants {

    @Value("${cms.chat.url}")
    private String cmsChat;

    @Value("${cms.chat.conversations.url}")
    private String cmsChatConversations;

    @Value("${cms.chat.v2.url}")
    private String cmsChatV2;

    @Value("${cms.chat.v2.conversation.url}")
    private String cmsChatV2Conversation;

    @Value("${cms.chat.v2.message.url}")
    private String cmsChatV2Message;

    @Value("${cms.chat.v2.conversations.by-participant-id.url}")
    private String cmsChatV2ConversationsByParticipantId;

    @Value("${cms.chat.v2.conversation.by-conversation-id.url}")
    private String cmsChatV2ConversationByConversationId;

    @Value("${cms.chat.v2.view.url}")
    private String cmsChatV2View;

    @Value("${cms.chat.v2.message.multimedia.url}")
    private String cmsChatV2MessageMultimedia;

    @Value("${cms.chat.v2.conversation.messages.url}")
    private String cmsChatV2ConversationMessages;

    @Value("${cms.chat.v2.presence.batch.url}")
    private String cmsChatV2PresenceBatch;

    @Value("${cms.chat.v2.conversation.by-conversation-id.participants.url}")
    private String cmsChatV2ConversationByConversationIdParticipants;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.participants.by-participant-id-to-remove.url}")
    private String cmsChatV2ConversationByConversationIdParticipantsByParticipantIdToRemove;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.participants.by-participant-id.admin.adminId.by-admin-id.isAdmin.by-is-admin.url}")
    private String
            cmsChatV2ConversationByConversationIdParticipantsByParticipantIdAdminAdminIdByAdminIdIsAdminByIsAdmin;

    @Value("${cms.chat.v2.conversation.by-conversation-id.participantId.by-participant-id.url}")
    private String cmsChatV2ConversationByConversationIdParticipantIdByParticipantId;

    @Value("${cms.chat.v2.conversation.by-conversation-id.clear.participantId.by-participant-id.url}")
    private String cmsChatV2ConversationByConversationIdClearParticipantIdByParticipantId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.download.participantId.by-participant-id.url}")
    private String cmsChatV2ConversationByConversationIdDownloadParticipantIdByParticipantId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.search.participantId.by-participant-id.query.by-id.url}")
    private String cmsChatV2ConversationByConversationIdSearchParticipantIdByParticipantIdQueryById;

    @Value(
            "${cms.chat.v2.message.by-message-id.participantId.by-participant-id.orgId.by-org-id.deleteForEveryone.by-delete-for-everyone.url}")
    private String
            cmsChatV2MessageByMessageIdParticipantIdByParticipantIdOrgIdByOrgIdDeleteForEveryoneByDeleteForEveryone;

    @Value(
            "${cms.chat.v2.message.by-message-id.pin.participantId.by-participant-id.orgId.by-org-id.url}")
    private String cmsChatV2MessageByMessageIdPinParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.message.by-message-id.unpin.participantId.by-participant-id.orgId.by-org-id.url}")
    private String cmsChatV2MessageByMessageIdUnpinParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.pinned.participantId.by-participant-id.orgId.by-org-id.url}")
    private String
            cmsChatV2ConversationByConversationIdPinnedParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.message.reply.conversationId.by-conversation-id.participantId.by-participant-id.orgId.by-org-id.url}")
    private String
            cmsChatV2MessageReplyConversationIdByConversationIdParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.block.participantId.by-participant-id.orgId.by-org-id.url}")
    private String cmsChatV2ConversationByConversationIdBlockParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.unblock.participantId.by-participant-id.orgId.by-org-id.url}")
    private String
            cmsChatV2ConversationByConversationIdUnblockParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.mute.participantId.by-participant-id.orgId.by-org-id.url}")
    private String cmsChatV2ConversationByConversationIdMuteParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.unmute.participantId.by-participant-id.orgId.by-org-id.url}")
    private String
            cmsChatV2ConversationByConversationIdUnmuteParticipantIdByParticipantIdOrgIdByOrgId;

    @Value(
            "${cms.chat.v2.conversation.by-conversation-id.exit.participantId.by-participant-id.orgId.by-org-id.url}")
    private String cmsChatV2ConversationByConversationIdExitParticipantIdByParticipantIdOrgIdByOrgId;

    @Value("${cms.chat.conversations.by-conversation-id.url}")
    private String cmsChatConversationsByConversationId;

    @Value("${cms.chat.conversations.by-conversation-id.messages.url}")
    private String cmsChatConversationsByConversationIdMessages;

    @Value("${cms.chat.conversations.by-conversation-id.participants.url}")
    private String cmsChatConversationsByConversationIdParticipants;

    @Value("${cms.chat.conversations.by-conversation-id.participants.by-user-id.url}")
    private String cmsChatConversationsByConversationIdParticipantsByUserId;

    @Value("${cms.chat.messages.url}")
    private String cmsChatMessages;

    @Value("${cms.chat.messages.by-message-id.url}")
    private String cmsChatMessagesByMessageId;

    @Value("${cms.chat.conversations.by-conversation-id.stats.url}")
    private String cmsChatConversationsByConversationIdStats;

    @Value("${cms.event-onboarding.url}")
    private String cmsEventOnboarding;

    @Value("${cms.event-onboarding.template.url}")
    private String cmsEventOnboardingTemplate;

    @Value("${cms.event-onboarding.template.params.url}")
    private String cmsEventOnboardingTemplateParams;

    @Value("${cms.event-onboarding.template.name.url}")
    private String cmsEventOnboardingTemplateName;

    @Value("${cms.event-onboarding.trigger.url}")
    private String cmsEventOnboardingTrigger;

    @Value("${cms.event-onboarding.event-hits.url}")
    private String cmsEventOnboardingEventHits;

    @Value("${cms.event-onboarding.event-status-breakdown.url}")
    private String cmsEventOnboardingEventStatusBreakdown;

    @Value("${cms.api.notifications.url}")
    private String cmsApiNotifications;

    @Value("${cms.api.notifications.analytics.url}")
    private String cmsApiNotificationsAnalytics;

    @Value("${cms.api.notifications.analytics.by-org.url}")
    private String cmsApiNotificationsAnalyticsByOrg;

    @Value("${cms.api.notifications.analytics.timeline.url}")
    private String cmsApiNotificationsAnalyticsTimeline;

    @Value("${cms.api.notifications.policies.url}")
    private String cmsApiNotificationsPolicies;

    @Value("${cms.api.notifications.policies.by-id.url}")
    private String cmsApiNotificationsPoliciesById;

    @Value("${cms.api.notifications.policies.event-types.url}")
    private String cmsApiNotificationsPoliciesEventTypes;
}
