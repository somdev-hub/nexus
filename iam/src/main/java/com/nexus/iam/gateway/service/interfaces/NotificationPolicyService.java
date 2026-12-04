package com.nexus.iam.gateway.service.interfaces;

import org.springframework.http.ResponseEntity;

/**
 * Gateway operations for notification policy management in the CMS service. Every operation
 * forwards the caller's bearer token downstream.
 */
public interface NotificationPolicyService {

    ResponseEntity<String> list(int page, int size, String eventType, String authToken);

    ResponseEntity<String> get(Long id, String authToken);

    ResponseEntity<String> create(String body, String authToken);

    ResponseEntity<String> update(Long id, String body, String authToken);

    ResponseEntity<String> deactivate(Long id, String authToken);

    ResponseEntity<String> eventTypes(String authToken);
}
