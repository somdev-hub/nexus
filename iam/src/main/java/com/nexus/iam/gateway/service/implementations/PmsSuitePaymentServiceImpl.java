package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.PmsSuitePaymentService;
import com.nexus.iam.properties.PmsWebConstants;
import com.nexus.iam.utils.CommonConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PmsSuitePaymentServiceImpl implements PmsSuitePaymentService {

    private final RestService restService;
    private final WebConstants webConstants;
    private final PmsWebConstants pms;
    private final CommonUtils commonUtils;

    @Override
    public ResponseEntity<?> createIntent(
            String body, String orgIdHeader, String idempotencyKey, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        if (idempotencyKey != null) {
            headers.put("Idempotency-Key", idempotencyKey);
        }
        return restService.iamRestCall(
                pms.getPmsSuitePaymentsIntents(), body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getByRef(String ref, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        String url =
                UriComponentsBuilder.fromUriString(pms.getPmsSuitePaymentsIntentsByRef())
                        .queryParam("ref", ref)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> payByRef(String body, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        return restService.iamRestCall(
                pms.getPmsSuitePaymentsIntentsPayByRef(), body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> cancel(String body, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        return restService.iamRestCall(
                pms.getPmsSuitePaymentsIntentsByRefCancel(), body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> list(
            String orgIdHeader, String orgId, String status, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(pms.getPmsSuitePaymentsIntents())
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize());
        if (orgId != null) {
            builder.queryParam("orgId", orgId);
        }
        if (status != null) {
            builder.queryParam("status", status);
        }
        return restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
    }
}
