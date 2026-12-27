package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.PmsMockPaymentService;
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
public class PmsMockPaymentServiceImpl implements PmsMockPaymentService {

    private final RestService restService;
    private final WebConstants webConstants;
    private final PmsWebConstants pms;
    private final CommonUtils commonUtils;

    @Override
    public ResponseEntity<?> initiate(
            String body, String orgIdHeader, String idempotencyKey, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        if (idempotencyKey != null) {
            headers.put("Idempotency-Key", idempotencyKey);
        }
        return restService.iamRestCall(
                pms.getPmsMockPaymentsInitiate(), body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> get(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        return restService.iamRestCall(
                CommonUtils.buildUrl(pms.getPmsMockPaymentsById(), id),
                null,
                headers,
                HttpMethod.GET,
                null);
    }

    @Override
    public ResponseEntity<?> list(
            String orgIdHeader,
            String orgId,
            String status,
            Long invoiceId,
            Pageable pageable,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(pms.getPmsMockPayments())
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize());
        if (orgId != null) {
            builder.queryParam("orgId", orgId);
        }
        if (status != null) {
            builder.queryParam("status", status);
        }
        if (invoiceId != null) {
            builder.queryParam("invoiceId", invoiceId);
        }
        return restService.iamRestCall(builder.toUriString(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> receipt(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        if (orgIdHeader != null) {
            headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        }
        return restService.iamRestCall(
                CommonUtils.buildUrl(pms.getPmsMockPaymentsByIdReceipt(), id),
                null,
                headers,
                HttpMethod.GET,
                null);
    }
}
