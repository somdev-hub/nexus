package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.NotificationPolicyService;
import com.nexus.iam.properties.CmsWebConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Pass-through gateway for the CMS notification policy APIs. The caller's token is forwarded
 * unchanged and downstream responses are returned as-is.
 */
@Service
@RequiredArgsConstructor
public class NotificationPolicyServiceImpl implements NotificationPolicyService {

    private static final String POLICIES_PATH = "/api/notifications/policies";

    private final RestService restService;
    private final WebConstants webConstants;
    private final CmsWebConstants cms;
    private final CommonUtils commonUtils;

    @Override
    public ResponseEntity<String> list(int page, int size, String eventType, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(cms.getCmsApiNotificationsPolicies())
                        .queryParam("page", page)
                        .queryParam("size", size);
        if (eventType != null && !eventType.isBlank()) {
            builder.queryParam("eventType", eventType);
        }
        return restService.iamRestCall(
                builder.toUriString(), null, commonUtils.buildJsonHeaders(authToken), HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<String> get(Long id, String authToken) {
        return restService.iamRestCall(
                CommonUtils.buildUrl(cms.getCmsApiNotificationsPoliciesById(), id),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.GET,
                null);
    }

    @Override
    public ResponseEntity<String> create(String body, String authToken) {
        return restService.iamRestCall(
                cms.getCmsApiNotificationsPolicies(),
                body,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.POST,
                null);
    }

    @Override
    public ResponseEntity<String> update(Long id, String body, String authToken) {
        return restService.iamRestCall(
                CommonUtils.buildUrl(cms.getCmsApiNotificationsPoliciesById(), id),
                body,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.PUT,
                null);
    }

    @Override
    public ResponseEntity<String> deactivate(Long id, String authToken) {
        return restService.iamRestCall(
                CommonUtils.buildUrl(cms.getCmsApiNotificationsPoliciesById(), id),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.DELETE,
                null);
    }

    @Override
    public ResponseEntity<String> eventTypes(String authToken) {
        return restService.iamRestCall(
                cms.getCmsApiNotificationsPoliciesEventTypes(),
                null,
                commonUtils.buildJsonHeaders(authToken),
                HttpMethod.GET,
                null);
    }
}
