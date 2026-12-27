package com.nexus.iam.gateway.service.interfaces;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

/**
 * Gateway operations for PMS suite payment intents.
 */
public interface PmsSuitePaymentService {

    ResponseEntity<?> createIntent(
            String body, String orgIdHeader, String idempotencyKey, String authToken);

    ResponseEntity<?> getByRef(String ref, String orgIdHeader, String authToken);

    ResponseEntity<?> payByRef(String body, String orgIdHeader, String authToken);

    ResponseEntity<?> cancel(String body, String orgIdHeader, String authToken);

    ResponseEntity<?> list(
            String orgIdHeader, String orgId, String status, Pageable pageable, String authToken);
}
