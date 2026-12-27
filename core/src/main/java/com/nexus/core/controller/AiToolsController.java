package com.nexus.core.controller;

import com.nexus.core.annotation.LogActivity;
import com.nexus.core.security.OrganizationContextHolder;
import com.nexus.core.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AI Tools Controller - AI-friendly endpoints for NexusBuddy tool calling.
 *
 * <p><b>Security.</b> These endpoints are machine-to-machine only: the security chain requires a
 * service token carrying {@code ROLE_INTERNAL_SERVICE}. The organization is taken from
 * {@code X-Organization-ID}, which the caller (NexusBuddy) sets from a context it has already
 * validated. The legacy {@code orgId} query parameter is accepted for backwards compatibility but
 * <b>ignored</b> — a caller (or a language model) can never choose the organization.
 *
 * <p>Base path: /core/ai-tools
 */
@RestController
@RequestMapping("/core/ai-tools")
@RequiredArgsConstructor
@Slf4j
public class AiToolsController {

    private final ProductService productService;
    private final StockService stockService;
    private final PurchaseOrderService purchaseOrderService;
    private final ShipmentService shipmentService;
    private final SupplierService supplierService;

    // ============================================
    // Product Tools
    // ============================================

    @GetMapping("/products")
    @LogActivity("AI Tool: List Products")
    public ResponseEntity<?> listProducts(@RequestParam(defaultValue = "20") int limit) {
        try {
            Long orgId = OrganizationContextHolder.requireOrganizationId();
            Pageable pageable = PageRequest.of(0, Math.min(limit, 50));
            return productService.getAllProductsByOrgId(orgId, pageable);
        } catch (Exception e) {
            log.error("AI Tool listProducts failed", e);
            return failure();
        }
    }

    @GetMapping("/products/{id}")
    @LogActivity("AI Tool: Get Product Details")
    public ResponseEntity<?> getProductDetails(@PathVariable Long id) {
        try {
            Long orgId = OrganizationContextHolder.requireOrganizationId();
            return productService.getProductByIdAndOrg(id, orgId);
        } catch (Exception e) {
            log.error("AI Tool getProductDetails failed", e);
            return failure();
        }
    }

    // ============================================
    // Stock Tools
    // ============================================

    @GetMapping("/stock")
    @LogActivity("AI Tool: Get Stock Levels")
    public ResponseEntity<?> getStockLevels(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Boolean belowReorderPoint,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            OrganizationContextHolder.requireOrganizationId();
            Pageable pageable = PageRequest.of(0, Math.min(limit, 50));
            return stockService.getAllStockByOrgId(warehouseId, null, belowReorderPoint, null, pageable);
        } catch (Exception e) {
            log.error("AI Tool getStockLevels failed", e);
            return failure();
        }
    }

    // ============================================
    // Purchase Order Tools
    // ============================================

    @GetMapping("/purchase-orders")
    @LogActivity("AI Tool: Get Purchase Orders")
    public ResponseEntity<?> getPurchaseOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            OrganizationContextHolder.requireOrganizationId();
            Pageable pageable = PageRequest.of(0, Math.min(limit, 50));
            return purchaseOrderService.getAllPurchaseOrders(status, pageable);
        } catch (Exception e) {
            log.error("AI Tool getPurchaseOrders failed", e);
            return failure();
        }
    }

    @GetMapping("/purchase-orders/{id}")
    @LogActivity("AI Tool: Get Purchase Order Details")
    public ResponseEntity<?> getPurchaseOrderDetails(@PathVariable Long id) {
        try {
            OrganizationContextHolder.requireOrganizationId();
            return purchaseOrderService.getPurchaseOrderById(id);
        } catch (Exception e) {
            log.error("AI Tool getPurchaseOrderDetails failed", e);
            return failure();
        }
    }

    // ============================================
    // Supplier Tools
    // ============================================

    @GetMapping("/suppliers")
    @LogActivity("AI Tool: Get Suppliers")
    public ResponseEntity<?> getSuppliers(@RequestParam(defaultValue = "20") int limit) {
        try {
            OrganizationContextHolder.requireOrganizationId();
            Pageable pageable = PageRequest.of(0, Math.min(limit, 50));
            return supplierService.getAllSuppliers(null, null, null, null, null, pageable);
        } catch (Exception e) {
            log.error("AI Tool getSuppliers failed", e);
            return failure();
        }
    }

    @GetMapping("/suppliers/{id}")
    @LogActivity("AI Tool: Get Supplier Details")
    public ResponseEntity<?> getSupplierDetails(@PathVariable Long id) {
        try {
            OrganizationContextHolder.requireOrganizationId();
            return supplierService.getSupplierById(id);
        } catch (Exception e) {
            log.error("AI Tool getSupplierDetails failed", e);
            return failure();
        }
    }

    // ============================================
    // Shipment Tools
    // ============================================

    @GetMapping("/shipments")
    @LogActivity("AI Tool: Get Shipments")
    public ResponseEntity<?> getShipments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            OrganizationContextHolder.requireOrganizationId();
            Pageable pageable = PageRequest.of(0, Math.min(limit, 50));
            if (status != null && !status.isBlank()) {
                try {
                    return ResponseEntity.ok(shipmentService.getShipmentsByStatus(
                            com.nexus.core.model.enums.ShipmentStatus.valueOf(status.toUpperCase()), pageable));
                } catch (IllegalArgumentException ignored) {
                    // fall through to "all"
                }
            }
            return ResponseEntity.ok(shipmentService.getAllShipments(pageable));
        } catch (Exception e) {
            log.error("AI Tool getShipments failed", e);
            return failure();
        }
    }

    @GetMapping("/shipments/{id}")
    @LogActivity("AI Tool: Get Shipment Details")
    public ResponseEntity<?> getShipmentDetails(@PathVariable Long id) {
        try {
            OrganizationContextHolder.requireOrganizationId();
            return shipmentService.getShipmentById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("error", "Shipment not found")));
        } catch (Exception e) {
            log.error("AI Tool getShipmentDetails failed", e);
            return failure();
        }
    }

    private ResponseEntity<?> failure() {
        // Never echo exception details to the caller: the model may repeat them in a chat answer.
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "tool unavailable"));
    }
}
