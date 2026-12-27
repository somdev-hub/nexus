package com.nexus.core.controller;

import com.nexus.core.annotation.LogActivity;
import com.nexus.core.payload.ChatToolResponse;
import com.nexus.core.service.implementations.ChatToolsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Chat tool surface consumed by NexusBuddy when it answers inside a conversation.
 *
 * <p>This is deliberately separate from {@code /core/ai-tools}: those endpoints return raw pages
 * meant for an administrator exploring the API, whereas these return a compact, display-ready
 * envelope that a language model can turn into a short answer. Both surfaces are
 * machine-to-machine only ({@code ROLE_INTERNAL_SERVICE}) and both take the organization from
 * {@code X-Organization-ID}, never from a parameter.
 *
 * <p>Base path: /core/chat-tools
 */
@RestController
@RequestMapping("/core/chat-tools")
@RequiredArgsConstructor
public class ChatToolsController {

    private final ChatToolsService chatToolsService;

    @GetMapping("/org-overview")
    @LogActivity("Chat Tool: Organisation Overview")
    public ResponseEntity<ChatToolResponse> orgOverview() {
        return ResponseEntity.ok(chatToolsService.orgOverview());
    }

    @GetMapping("/purchase-orders")
    @LogActivity("Chat Tool: Summarise Purchase Orders")
    public ResponseEntity<ChatToolResponse> purchaseOrders(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(chatToolsService.summarizePurchaseOrders(status));
    }

    @GetMapping("/purchase-orders/{reference}")
    @LogActivity("Chat Tool: Find Purchase Order")
    public ResponseEntity<ChatToolResponse> purchaseOrder(@PathVariable String reference) {
        return ResponseEntity.ok(chatToolsService.findPurchaseOrder(reference));
    }

    @GetMapping("/incoming-orders")
    @LogActivity("Chat Tool: Summarise Incoming Supplier Orders")
    public ResponseEntity<ChatToolResponse> incomingOrders(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(chatToolsService.summarizeIncomingOrders(status));
    }

    @GetMapping("/stock")
    @LogActivity("Chat Tool: Summarise Stock")
    public ResponseEntity<ChatToolResponse> stock() {
        return ResponseEntity.ok(chatToolsService.summarizeStock());
    }

    @GetMapping("/products")
    @LogActivity("Chat Tool: Find Products")
    public ResponseEntity<ChatToolResponse> products(
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(chatToolsService.findProduct(query));
    }

    @GetMapping("/shipments")
    @LogActivity("Chat Tool: Summarise Shipments")
    public ResponseEntity<ChatToolResponse> shipments() {
        return ResponseEntity.ok(chatToolsService.summarizeShipments());
    }
}
