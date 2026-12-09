package com.nexus.core.security;

/**
 * Contract shared by the services that accept machine-to-machine calls.
 *
 * <p>The platform uses a Keycloak confidential client ({@code nexus-internal}) that obtains a
 * token with the {@code client_credentials} grant. The client's service account is assigned the
 * realm role {@link #ROLE}, which Spring Security exposes as {@code ROLE_INTERNAL_SERVICE}.
 *
 * <p>Only calls carrying that role may assert an organization through
 * {@code X-Organization-ID}; a normal user token never has it, so a user cannot pretend to act
 * for another organization.
 */
public final class InternalServiceRole {

    /** Realm role assigned to the {@code nexus-internal} service account. */
    public static final String ROLE = "INTERNAL_SERVICE";

    /** Header carrying the organization the internal caller is acting for. */
    public static final String ORGANIZATION_ID_HEADER = OrganizationContextFilter.ORGANIZATION_ID_HEADER;

    /** Header carrying the end user on whose behalf the internal caller acts (audit only). */
    public static final String ACTOR_USER_HEADER = "X-Actor-User-Id";

    /** Header carrying the organization type, used only for prompt/tool selection. */
    public static final String ORGANIZATION_TYPE_HEADER = "X-Organization-Type";

    private InternalServiceRole() {
        // Utility class - not instantiable
    }
}
