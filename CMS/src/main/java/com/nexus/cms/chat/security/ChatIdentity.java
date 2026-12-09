package com.nexus.cms.chat.security;

import java.util.List;

/**
 * The person a chat request is acting as, resolved from a validated token.
 *
 * @param userId          the CMS/IAM user id (the chat participant id)
 * @param orgId           the user's home organisation
 * @param email           the user's email, when the token exposes it
 * @param organizationIds every organisation the user belongs to
 */
public record ChatIdentity(Long userId, Long orgId, String email, List<Long> organizationIds) {

    public List<Long> organizations() {
        return organizationIds != null ? organizationIds : List.of();
    }

    /**
     * Whether the token shows the user belongs to {@code org}. An empty organisation list means
     * "unknown" (the claim was absent), not "belongs to none"; callers then rely on the participant
     * row instead of failing every request.
     */
    public boolean mayActFor(Long org) {
        if (org == null) {
            return true;
        }
        List<Long> organizations = organizations();
        return organizations.isEmpty() || organizations.contains(org);
    }
}
