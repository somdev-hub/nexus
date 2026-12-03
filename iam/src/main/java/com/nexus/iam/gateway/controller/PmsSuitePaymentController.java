package com.nexus.iam.gateway.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.iam.gateway.service.interfaces.PmsSuitePaymentService;

import lombok.RequiredArgsConstructor;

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
      @RequestHeader(value = "X-Organization-ID", required = false) String orgIdHeader,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return pmsSuitePaymentService.createIntent(body, orgIdHeader, idempotencyKey, authToken);
  }

  @GetMapping("/intents/by-ref")
  public ResponseEntity<?> getByRef(
      @RequestParam String ref,
      @RequestHeader(value = "X-Organization-ID", required = false) String orgIdHeader,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return pmsSuitePaymentService.getByRef(ref, orgIdHeader, authToken);
  }

  @PostMapping("/intents/pay-by-ref")
  public ResponseEntity<?> payByRef(
      @RequestBody String body,
      @RequestHeader(value = "X-Organization-ID", required = false) String orgIdHeader,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return pmsSuitePaymentService.payByRef(body, orgIdHeader, authToken);
  }

  @PostMapping("/intents/by-ref/cancel")
  public ResponseEntity<?> cancel(
      @RequestBody String body,
      @RequestHeader(value = "X-Organization-ID", required = false) String orgIdHeader,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return pmsSuitePaymentService.cancel(body, orgIdHeader, authToken);
  }

  @GetMapping("/intents")
  public ResponseEntity<?> list(
      @PageableDefault(size = 20) Pageable pageable,
      @RequestHeader(value = "X-Organization-ID", required = false) String orgIdHeader,
      @RequestParam(required = false) String orgId,
      @RequestParam(required = false) String status,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return pmsSuitePaymentService.list(orgIdHeader, orgId, status, pageable, authToken);
  }
}
