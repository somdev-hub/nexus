package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.PmsSuitePaymentService;
import com.nexus.iam.utils.CommonConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iam/pms/suite-payments")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PmsSuitePaymentController {

    private final PmsSuitePaymentService pmsSuitePaymentService;

    @PostMapping("/intents")
    public ResponseEntity<?> createIntent(
            @RequestBody String body,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsSuitePaymentService.createIntent(body, orgIdHeader, idempotencyKey, authToken);
    }

    @GetMapping("/intents/by-ref")
    public ResponseEntity<?> getByRef(
            @RequestParam String ref,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsSuitePaymentService.getByRef(ref, orgIdHeader, authToken);
    }

    @PostMapping("/intents/pay-by-ref")
    public ResponseEntity<?> payByRef(
            @RequestBody String body,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsSuitePaymentService.payByRef(body, orgIdHeader, authToken);
    }

    @PostMapping("/intents/by-ref/cancel")
    public ResponseEntity<?> cancel(
            @RequestBody String body,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsSuitePaymentService.cancel(body, orgIdHeader, authToken);
    }

    @GetMapping("/intents")
    public ResponseEntity<?> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(value = CommonConstants.X_ORGANIZATION_ID, required = false) String orgIdHeader,
            @RequestParam(required = false) String orgId,
            @RequestParam(required = false) String status,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return pmsSuitePaymentService.list(orgIdHeader, orgId, status, pageable, authToken);
    }
}
