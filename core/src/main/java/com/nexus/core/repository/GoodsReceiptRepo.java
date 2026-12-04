package com.nexus.core.repository;

import com.nexus.core.model.entities.GoodsReceipt;
import com.nexus.core.model.enums.GoodsReceiptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GoodsReceiptRepo extends JpaRepository<GoodsReceipt, Long> {

    Page<GoodsReceipt> findByPurchaseOrderPurchaseOrderId(Long purchaseOrderId, Pageable pageable);

    Optional<List<GoodsReceipt>> findByPurchaseOrderPurchaseOrderId(Long purchaseOrderId);

    Page<GoodsReceipt> findBySupplierSupplierId(Long supplierId, Pageable pageable);

    Page<GoodsReceipt> findByStatus(GoodsReceiptStatus status, Pageable pageable);

    @Query("SELECT gr FROM GoodsReceipt gr WHERE gr.purchaseOrder.purchaseOrderId = :poId AND gr.status = :status")
    Page<GoodsReceipt> findByPurchaseOrderAndStatus(@Param("poId") Long poId,
                                                    @Param("status") GoodsReceiptStatus status, Pageable pageable);

    @Query("SELECT gr FROM GoodsReceipt gr WHERE gr.purchaseOrder.purchaseOrderId = :poId AND gr.status IN :statuses")
    Page<GoodsReceipt> findByPurchaseOrderAndStatuses(@Param("poId") Long poId,
                                                      @Param("statuses") List<GoodsReceiptStatus> statuses, Pageable pageable);

    @Query("SELECT gr FROM GoodsReceipt gr WHERE gr.purchaseOrder.buyerOrg.accountId = :orgId")
    Page<GoodsReceipt> findByPurchaseOrderBuyerOrgId(@Param("orgId") Long orgId, Pageable pageable);

    // Retailer-visible receipts include both PO receipts and core-shipment
    // receipts (consignment fill / VMI replenishment), which have no PO.
    // LEFT JOIN is essential: PO receipts have a null shipment, so an inner
    // join on shipment would silently drop them.
    @Query("""
            SELECT gr FROM GoodsReceipt gr
            LEFT JOIN gr.shipment s
            LEFT JOIN s.retailerOrg ro
            WHERE (gr.purchaseOrder.buyerOrg.accountId = :orgId
            	OR ro.accountId = :orgId)
            AND (:status IS NULL OR gr.status = :status)
            """)
    Page<GoodsReceipt> findVisibleToRetailer(@Param("orgId") Long orgId,
                                             @Param("status") GoodsReceiptStatus status, Pageable pageable);

    @Query("""
            SELECT gr FROM GoodsReceipt gr
            LEFT JOIN gr.shipment s
            LEFT JOIN s.retailerOrg ro
            WHERE gr.goodsReceiptId = :id
            AND (gr.purchaseOrder.buyerOrg.accountId = :orgId
            	OR ro.accountId = :orgId)
            """)
    GoodsReceipt findVisibleToRetailerById(@Param("id") Long id, @Param("orgId") Long orgId);

    Page<GoodsReceipt> findByShipmentShipmentId(Long shipmentId, Pageable pageable);

    @Query("SELECT gr FROM GoodsReceipt gr WHERE gr.goodsReceiptId = :id AND gr.purchaseOrder.buyerOrg.accountId = :orgId")
    GoodsReceipt findByGoodsReceiptIdAndPurchaseOrderBuyerOrgId(@Param("id") Long id, @Param("orgId") Long orgId);

    // Supplier-visible receipts: shared by the retailer, for a PO whose
    // supplier side is the caller's org (via the PO or the receipt row).
    @Query("""
            SELECT gr FROM GoodsReceipt gr
            WHERE gr.sharedWithSupplier = true
            AND (gr.purchaseOrder.supplierOrg.accountId = :orgId
            	OR gr.supplier.supplierOrgAccountId = :orgId)
            AND (:status IS NULL OR gr.status = :status)
            """)
    Page<GoodsReceipt> findSharedWithSupplierOrg(@Param("orgId") Long orgId,
                                                 @Param("status") GoodsReceiptStatus status, Pageable pageable);

    @Query("""
            SELECT gr FROM GoodsReceipt gr
            WHERE gr.goodsReceiptId = :id AND gr.sharedWithSupplier = true
            AND (gr.purchaseOrder.supplierOrg.accountId = :orgId
            	OR gr.supplier.supplierOrgAccountId = :orgId)
            """)
    GoodsReceipt findSharedByIdAndSupplierOrg(@Param("id") Long id, @Param("orgId") Long orgId);

    boolean existsByGrNumber(String grNumber);
}