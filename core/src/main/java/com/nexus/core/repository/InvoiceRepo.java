package com.nexus.core.repository;

import com.nexus.core.model.entities.Invoice;
import com.nexus.core.model.enums.InvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepo extends JpaRepository<Invoice, Long> {

    Page<Invoice> findByPurchaseOrderPurchaseOrderId(Long purchaseOrderId, Pageable pageable);

    Optional<List<Invoice>> findByPurchaseOrderPurchaseOrderId(Long purchaseOrderId);

    Page<Invoice> findBySupplierSupplierId(Long supplierId, Pageable pageable);

    Page<Invoice> findByStatus(InvoiceStatus status, Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.purchaseOrder.purchaseOrderId = :poId AND i.status = :status")
    Page<Invoice> findByPurchaseOrderAndStatus(@Param("poId") Long poId, @Param("status") InvoiceStatus status,
                                               Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.purchaseOrder.buyerOrg.accountId = :orgId")
    Page<Invoice> findByPurchaseOrderBuyerOrgId(@Param("orgId") Long orgId, Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceId = :id AND i.purchaseOrder.buyerOrg.accountId = :orgId")
    Invoice findByInvoiceIdAndPurchaseOrderBuyerOrgId(@Param("id") Long id, @Param("orgId") Long orgId);

    boolean existsByInvoiceNumber(String invoiceNumber);

    // Single invoice visible to a supplier org (same predicate family as
    // findSupplierVisibleInvoices, plus the receipt-row fallback).
    @Query("""
            SELECT i FROM Invoice i JOIN i.purchaseOrder po
            LEFT JOIN po.supplierOrg so LEFT JOIN po.partnership p
            LEFT JOIN p.secondaryOrg sec LEFT JOIN p.primaryOrg pri
            WHERE i.invoiceId = :id
            AND (so.accountId = :orgId
            	OR sec.accountId = :orgId
            	OR pri.accountId = :orgId
            	OR i.supplier.supplierOrgAccountId = :orgId)
            """)
    Invoice findByInvoiceIdAndSupplierOrg(@Param("id") Long id, @Param("orgId") Long orgId);

    // Invoices visible to a supplier org via the linked purchase order's supplier scope
    // (same visibility predicate as PurchaseOrderRepo.findSupplierVisibleOrders,
    // including the pre-release exclusion).
    @Query("""
            SELECT i FROM Invoice i JOIN i.purchaseOrder po
            LEFT JOIN po.supplierOrg so LEFT JOIN po.partnership p
            LEFT JOIN p.secondaryOrg sec LEFT JOIN p.primaryOrg pri
            LEFT JOIN po.buyerOrg b
            WHERE po.status NOT IN (
            	com.nexus.core.model.enums.PurchaseOrderStatus.DRAFT,
            	com.nexus.core.model.enums.PurchaseOrderStatus.PENDING_APPROVAL,
            	com.nexus.core.model.enums.PurchaseOrderStatus.APPROVED,
            	com.nexus.core.model.enums.PurchaseOrderStatus.REJECTED)
            AND (so.accountId = :orgId
            	OR sec.accountId = :orgId
            	OR pri.accountId = :orgId
            	OR (po.supplierOrg IS NULL AND po.status = com.nexus.core.model.enums.PurchaseOrderStatus.SENT_TO_SUPPLIER))
            AND (:buyerOrgId IS NULL OR b.accountId = :buyerOrgId)
            AND (:status IS NULL OR i.status = :status)
            """)
    Page<Invoice> findSupplierVisibleInvoices(@Param("orgId") Long orgId,
                                              @Param("buyerOrgId") Long buyerOrgId,
                                              @Param("status") InvoiceStatus status, Pageable pageable);
}