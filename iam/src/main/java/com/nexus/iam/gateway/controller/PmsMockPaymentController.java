package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.PmsMockPaymentService;
import com.nexus.iam.utils.CommonConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iam/pms/mock-payments")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PmsMockPaymentController {

    private final PmsMockPaymentService pmsMockPaymentService;

    @PostMapping("/initiate")
    public ResponseEntity<?> initiate(
            @RequestBody String body,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsMockPaymentService.initiate(body, orgIdHeader, idempotencyKey, authToken);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(
            @PathVariable Long id,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsMockPaymentService.get(id, orgIdHeader, authToken);
    }

    @GetMapping
    public ResponseEntity<?> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestParam(required = false) String orgId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long invoiceId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsMockPaymentService.list(orgIdHeader, orgId, status, invoiceId, pageable, authToken);
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<?> receipt(
            @PathVariable Long id,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsMockPaymentService.receipt(id, orgIdHeader, authToken);
    }
}
