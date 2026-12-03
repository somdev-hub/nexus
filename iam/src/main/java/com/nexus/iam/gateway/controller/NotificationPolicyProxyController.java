package com.nexus.iam.gateway.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.iam.gateway.service.interfaces.NotificationPolicyService;

import lombok.RequiredArgsConstructor;

/**
 * Proxies notification policy CRUD to CMS. The caller's bearer token is forwarded to the downstream
 * service.
 */
@RestController
@RequestMapping("/api/notifications/policies")
@RequiredArgsConstructor
public class NotificationPolicyProxyController {

  private final NotificationPolicyService notificationPolicyService;

  @GetMapping
  public ResponseEntity<?> list(
      @RequestParam(required = false) String eventType,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "50") int size,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return notificationPolicyService.list(page, size, eventType, authToken);
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> get(
      @PathVariable Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return notificationPolicyService.get(id, authToken);
  }

  @PostMapping
  public ResponseEntity<?> create(
      @RequestBody String body, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return notificationPolicyService.create(body, authToken);
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> update(
      @RequestBody String body,
      @PathVariable Long id,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return notificationPolicyService.update(id, body, authToken);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> deactivate(
      @PathVariable Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return notificationPolicyService.deactivate(id, authToken);
  }

  @GetMapping("/event-types")
  public ResponseEntity<?> eventTypes(@RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
    return notificationPolicyService.eventTypes(authToken);
  }
}
