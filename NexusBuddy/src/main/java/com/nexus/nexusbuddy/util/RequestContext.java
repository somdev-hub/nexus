package com.nexus.nexusbuddy.util;

/**
 * ThreadLocal holder for request context (orgId, userId) during chat processing.
 * Set by ChatServiceImpl before AI invocation, read by DynamicToolProvider during tool execution.
 */
public class RequestContext {
    private static final ThreadLocal<Long> ORG_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ORG_TYPE = new ThreadLocal<>();

    public static void setOrgId(Long orgId) {
        ORG_ID.set(orgId);
    }

    public static Long getOrgId() {
        return ORG_ID.get();
    }

    public static void setUserId(String userId) {
        USER_ID.set(userId);
    }

    public static String getUserId() {
        return USER_ID.get();
    }

    /**
     * Organization type (RETAILER, SUPPLIER, LOGISTICS...) used to decide which tools
     * make sense for the asking user. It is never used for authorization on its own.
     */
    public static void setOrgType(String orgType) {
        ORG_TYPE.set(orgType);
    }

    public static String getOrgType() {
        return ORG_TYPE.get();
    }

    public static void clear() {
        ORG_ID.remove();
        USER_ID.remove();
        ORG_TYPE.remove();
    }
}