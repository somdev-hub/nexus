package com.nexus.core.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.core.exception.OrganizationContextException;
import com.nexus.core.utils.CommonUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.nexus.core.config.ActivityLoggingAspect.claimValueResolver;

/**
 * Filter to validate and establish organization context from X-Organization-ID
 * header.
 * <p>
 * This filter implements FR-FOUND-001: Organization Context
 * - Extracts X-Organization-ID header from request
 * - Validates that the authenticated user has access to the requested
 * organization via IAM service
 * - Sets organization context in request attributes for downstream use
 *
 * <p>Machine-to-machine calls ({@code /core/ai-tools/**}, {@code /core/chat-tools/**}) carry a
 * service token with the {@code INTERNAL_SERVICE} role instead of a user token. For those the
 * organization is taken from the header directly — the caller is a trusted internal service and
 * the role is enforced by the security chain. A user token can never take this branch, so it can
 * never assert an organization.
 */
@Component
@RequiredArgsConstructor
public class OrganizationContextFilter extends OncePerRequestFilter {

    public static final String ORGANIZATION_ID_HEADER = "X-Organization-ID";
    public static final String ORGANIZATION_CONTEXT_ATTRIBUTE = "suite.organizationContext";
    public static final String ORGANIZATION_TYPE_ATTRIBUTE = "suite.organizationType";
    public static final String AUTH_TOKEN_ATTRIBUTE = "suite.authToken";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final CommonUtils commonUtils;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        // Skip organization context validation for public endpoints
        if (isPublicEndpoint(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract organization ID from header
        String orgIdHeader = request.getHeader(ORGANIZATION_ID_HEADER);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String authToken = extractAuthToken(request);
        if (authToken != null) {
            request.setAttribute(AUTH_TOKEN_ATTRIBUTE, authToken);
        }

        // Trusted machine-to-machine path. The security chain already guaranteed that the
        // principal carries ROLE_INTERNAL_SERVICE, so the asserted organization is accepted
        // as-is instead of being validated against a (non-existent) user.
        if (isInternalService(authentication)) {
            if (!StringUtils.hasText(orgIdHeader)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Missing required header: " + ORGANIZATION_ID_HEADER);
                return;
            }
            try {
                Long organizationId = Long.parseLong(orgIdHeader.trim());
                setOrganizationContext(request, organizationId);
                String orgType = request.getHeader(InternalServiceRole.ORGANIZATION_TYPE_HEADER);
                if (StringUtils.hasText(orgType)) {
                    request.setAttribute(ORGANIZATION_TYPE_ATTRIBUTE, orgType.trim());
                }
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid organization ID format: " + orgIdHeader);
                return;
            }
            filterChain.doFilter(request, response);
            return;
        }

        if (!StringUtils.hasText(orgIdHeader)) {
            // For endpoints that require organization context, reject if missing
            if (requiresOrganizationContext(requestPath)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Missing required header: " + ORGANIZATION_ID_HEADER);
                return;
            }
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Long organizationId = Long.parseLong(orgIdHeader);

            // Validate organization exists and is active via IAM service
            if (authToken != null) {
                var orgResponse = commonUtils.getOrganizationFromIam(organizationId, authToken);
                if (!orgResponse.getStatusCode().is2xxSuccessful()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "Organization not found: " + organizationId);
                    return;
                }

                // Parse organization details from IAM response
                JsonNode orgNode = objectMapper.readTree(orgResponse.getBody());
                boolean isActive = orgNode.path("isActive").asBoolean(true);
                String orgType = orgNode.path("orgType").asText();

                // Validate organization is active
                if (!isActive) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN,
                            "Organization is not active: " + organizationId);
                    return;
                }

                // Validate user has access to this organization
                if (authentication != null && authentication.isAuthenticated()
                        && !"anonymousUser".equals(authentication.getPrincipal())) {

                    Long userId = extractUserId(authentication);
                    if (userId != null
                            && !commonUtils.validateUserOrganizationAccess(userId, organizationId, authToken)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN,
                                "User does not have access to organization: " + organizationId);
                        return;
                    }
                }

                // Set organization context in request attributes
                request.setAttribute(ORGANIZATION_CONTEXT_ATTRIBUTE, orgNode);
                request.setAttribute(ORGANIZATION_TYPE_ATTRIBUTE, orgType);
            }

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid organization ID format: " + orgIdHeader);
            return;
        } catch (OrganizationContextException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Whether the current principal is a trusted internal service (not an end user).
     */
    private boolean isInternalService(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (("ROLE_" + InternalServiceRole.ROLE).equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Publish the organization id in the same shape downstream services already expect.
     */
    private void setOrganizationContext(HttpServletRequest request, Long organizationId) {
        JsonNode orgNode = OBJECT_MAPPER.valueToTree(
                java.util.Map.of("orgId", organizationId, "id", organizationId));
        request.setAttribute(ORGANIZATION_CONTEXT_ATTRIBUTE, orgNode);
    }

    /**
     * Extract Authorization token from request.
     */
    private String extractAuthToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader;
        }
        return null;
    }

    /**
     * Extract user ID from authentication.
     * JWT claims are untyped, so read defensively: a naive
     * {@code Long userId = jwt.getClaim(...)} throws ClassCastException when
     * the claim is a String (e.g. Keycloak UUID) or Integer.
     */
    private Long extractUserId(Authentication authentication) {
        // Try to get user ID from JWT claims or principal
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            Long userId = parseUserIdClaim(jwt.getClaim("user_id"));
            if (userId != null) {
                return userId;
            }

            userId = parseUserIdClaim(jwt.getClaim("sub"));
            return userId;
        }
        return null;
    }

    private Long parseUserIdClaim(Object claim) {
        return claimValueResolver(claim);
    }

    /**
     * Check if the endpoint requires organization context.
     * Suite API endpoints that operate on organization-scoped data require context.
     */
    private boolean requiresOrganizationContext(String requestPath) {
        return requestPath.startsWith("/core/") && !requestPath.startsWith("/core/public/");
    }

    /**
     * Check if endpoint is public (doesn't require authentication or org context).
     */
    private boolean isPublicEndpoint(String requestPath) {
        return requestPath.startsWith("/actuator/")
                || requestPath.startsWith("/swagger-ui/")
                || requestPath.startsWith("/v3/api-docs/")
                || requestPath.startsWith("/core/public/");
    }
}
