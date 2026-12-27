package com.nexus.core.service.interfaces;

import com.nexus.core.payload.PurchaseOrderDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface PurchaseOrderService {

    ResponseEntity<?> createPurchaseOrder(PurchaseOrderDto poDto);

    ResponseEntity<?> getPurchaseOrderById(Long id);

    ResponseEntity<?> getAllPurchaseOrders(String status, Pageable pageable);

    /**
     * Purchase orders that have been released to the acting organization as a supplier.
     *
     * <p>This is the supplier-side counterpart of {@link #getAllPurchaseOrders(String, Pageable)}
     * and is what the chat assistant uses when a supplier asks "what orders are addressed to me".
     * It deliberately does <b>not</b> use the buyer-side query: a supplier must never see a
     * retailer's pre-release (DRAFT/PENDING_APPROVAL/APPROVED/REJECTED) orders.
     */
    ResponseEntity<?> getIncomingSupplierOrders(String status, Pageable pageable);

    ResponseEntity<?> updatePurchaseOrder(Long id, PurchaseOrderDto poDto);

    ResponseEntity<?> deletePurchaseOrder(Long id);

    ResponseEntity<?> transitionStatus(Long id, com.nexus.core.model.enums.PurchaseOrderStatus newStatus,
                                       Map<String, Object> params);

    ResponseEntity<?> createAmendment(Long parentPoId, PurchaseOrderDto amendmentDto);

    ResponseEntity<?> getAmendmentsByParentPoId(Long parentPoId);

    // Blanket Order methods (FR-RET-004)
    ResponseEntity<?> processBlanketOrderReleases(Long blanketPoId);

    ResponseEntity<?> getBlanketOrders(Pageable pageable);

    ResponseEntity<?> getBlanketOrderReleases(Long blanketPoId);
}