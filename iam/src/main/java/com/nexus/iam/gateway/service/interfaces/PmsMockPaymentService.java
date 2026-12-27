package com.nexus.iam.gateway.service.interfaces;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

/**
 * Gateway operations for PMS mock payments.
 */
public interface PmsMockPaymentService {

    ResponseEntity<?> initiate(
            String body, String orgIdHeader, String idempotencyKey, String authToken);

    ResponseEntity<?> get(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> list(
            String orgIdHeader,
            String orgId,
            String status,
            Long invoiceId,
            Pageable pageable,
            String authToken);

    ResponseEntity<?> receipt(Long id, String orgIdHeader, String authToken);
}
