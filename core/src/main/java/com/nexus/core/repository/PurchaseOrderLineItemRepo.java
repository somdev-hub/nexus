package com.nexus.core.repository;

import com.nexus.core.model.entities.PurchaseOrderLineItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PurchaseOrderLineItemRepo extends JpaRepository<PurchaseOrderLineItem, Long> {

    List<PurchaseOrderLineItem> findByPurchaseOrderPurchaseOrderId(Long purchaseOrderId);

    Optional<PurchaseOrderLineItem> findByLineItemIdAndPurchaseOrderPurchaseOrderId(Long lineItemId,
                                                                                    Long purchaseOrderId);

    Optional<PurchaseOrderLineItem> findByLineItemId(Long lineItemId);

    List<PurchaseOrderLineItem> findByMaterialMaterialId(Long materialId);

    Page<PurchaseOrderLineItem> findByPurchaseOrderPurchaseOrderId(Long purchaseOrderId, Pageable pageable);
}