package com.nexus.iam.gateway.service.interfaces;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

/**
 * Core Retailer Service Interface
 *
 * <p>Defines retailer-specific Core module operations through IAM gateway. All HTTP calls to Core
 * module are handled here.
 */
public interface CoreRetailerService {

    ResponseEntity<?> addProduct(String productDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getProduct(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllProducts(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> updateProduct(Long id, String productDto, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteProduct(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> browseSupplierCatalog(
            String search,
            String category,
            String family,
            Long supplierOrgId,
            String orgIdHeader,
            Pageable pageable,
            String authToken);

    ResponseEntity<?> addMaterial(String materialDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getMaterial(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllMaterials(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> addWarehouse(String warehouseDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getWarehouse(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllWarehouses(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> setProductionCapacity(Double capacity, String orgIdHeader, String authToken);

    ResponseEntity<?> addOrder(String orderDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getOrder(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllOrders(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> addPartnership(String partnershipDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getPartnership(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllPartnerships(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getAllPartnerships(
            String orgIdHeader, Pageable pageable, String partnershipType, String authToken);

    ResponseEntity<?> getPartnershipsByStatus(
            String status, String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getActivePartnerships(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> updatePartnershipStatus(
            Long id, String body, String orgIdHeader, String authToken);

    ResponseEntity<?> updatePartnership(
            Long id, String partnershipDto, String orgIdHeader, String authToken);

    // Partnership Agreement with DMS Integration
    ResponseEntity<?> uploadPartnershipAgreement(
            Long id,
            MultipartFile file,
            String documentName,
            String remarks,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> getPartnershipAgreement(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> deletePartnershipAgreement(Long id, String orgIdHeader, String authToken);

    // Partnership Lifecycle Management
    ResponseEntity<?> transitionPartnershipStatus(
            Long id, String transitionDto, String orgIdHeader, String authToken);

    // Partnership Invitation Endpoints
    ResponseEntity<?> createPartnershipInvitation(
            String invitationDto, String orgIdHeader, String authToken);

    ResponseEntity<?> respondToPartnershipInvitation(
            Long id, String responseDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getPartnershipInvitation(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getSentPartnershipInvitations(
            String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getReceivedPartnershipInvitations(
            String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getPendingPartnershipInvitations(
            String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> withdrawPartnershipInvitation(Long id, String orgIdHeader, String authToken);

    // Supplier Discovery Endpoints
    ResponseEntity<?> discoverSuppliers(
            String filterDto, String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> qualifySupplier(String qualificationDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierQualification(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllSupplierQualifications(
            String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> updateSupplierQualificationStatus(
            Long id, String status, String rejectionReason, String orgIdHeader, String authToken);

    // Supplier Management Endpoints
    ResponseEntity<?> addSupplier(String supplierDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplier(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllSuppliers(
            String orgIdHeader,
            Pageable pageable,
            Long accountId,
            String category,
            String location,
            Double minRating,
            String certification,
            String authToken);

    // Purchase Order Endpoints
    ResponseEntity<?> createPurchaseOrder(String poDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getPurchaseOrder(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllPurchaseOrders(
            String orgIdHeader, Pageable pageable, String status, String authToken);

    ResponseEntity<?> updatePurchaseOrder(
            Long id, String poDto, String orgIdHeader, String authToken);

    ResponseEntity<?> deletePurchaseOrder(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> transitionPurchaseOrderStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken);

    ResponseEntity<?> createPurchaseOrderAmendment(
            Long parentPoId, String amendmentDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getPurchaseOrderAmendments(
            Long parentPoId, String orgIdHeader, String authToken);

    // Blanket Order Endpoints (FR-RET-004)
    ResponseEntity<?> processBlanketOrderReleases(
            Long blanketPoId, String orgIdHeader, String authToken);

    ResponseEntity<?> getBlanketOrders(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getBlanketOrderReleases(Long blanketPoId, String orgIdHeader, String authToken);

    // Stock/Inventory Endpoints
    ResponseEntity<?> addStock(String stockDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getStock(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllStocks(
            String orgIdHeader,
            Pageable pageable,
            Long warehouseId,
            Long materialId,
            Boolean belowReorderPoint,
            Boolean atOrBelowMinLevel,
            String authToken);

    ResponseEntity<?> getInventoryValuation(String orgIdHeader, String authToken);

    ResponseEntity<?> getWarehouseInventoryValuation(
            Long warehouseId, String orgIdHeader, String authToken);

    ResponseEntity<?> adjustStock(
            Long stockId,
            Double quantity,
            String reason,
            String referenceType,
            Long referenceId,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> reserveStock(
            Long stockId,
            Double quantity,
            String referenceType,
            Long referenceId,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> releaseReservation(
            Long stockId,
            Double quantity,
            String referenceType,
            Long referenceId,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> transferStock(
            Long fromStockId,
            Long toWarehouseId,
            Double quantity,
            String reason,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> recordCycleCount(
            Long stockId, Double countedQuantity, String countedBy, String orgIdHeader, String authToken);

    ResponseEntity<?> getReorderSuggestions(String orgIdHeader, String authToken);

    ResponseEntity<?> updateStockSettings(
            Long stockId,
            Double reorderPoint,
            Double reorderQuantity,
            Double minStockLevel,
            Double maxStockLevel,
            String orgIdHeader,
            String authToken);

    // Stock Movement Endpoints
    ResponseEntity<?> addStockMovement(String movementDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getStockMovement(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllStockMovements(
            String orgIdHeader,
            Pageable pageable,
            Long stockId,
            Long warehouseId,
            String type,
            String referenceType,
            Long referenceId,
            String batchNumber,
            java.sql.Timestamp beforeDate,
            java.sql.Timestamp start,
            java.sql.Timestamp end,
            Long materialId,
            String authToken);

    ResponseEntity<?> getMovementSummary(
            java.sql.Timestamp start, java.sql.Timestamp end, String orgIdHeader, String authToken);

    // Goods Receipt Endpoints
    ResponseEntity<?> createGoodsReceipt(String grDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getGoodsReceipt(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllGoodsReceipts(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long purchaseOrderId,
            Long supplierId,
            Long shipmentId,
            String authToken);

    ResponseEntity<?> getGoodsReceiptSource(Long shipmentId, String orgIdHeader, String authToken);

    ResponseEntity<?> updateGoodsReceipt(Long id, String grDto, String orgIdHeader, String authToken);

    ResponseEntity<?> transitionGoodsReceiptStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken);

    // Production Endpoints
    ResponseEntity<?> createProductionOrder(
            Long productId,
            Double quantity,
            Long warehouseId,
            String notes,
            String deadline,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> getProductionOrders(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getProductionOrder(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> allocateProductionOrder(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> startProduction(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> completeProduction(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> cancelProduction(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> releaseBatch(Long stockId, String orgIdHeader, String authToken);

    // Retailer Consignment/VMI Endpoints
    ResponseEntity<?> getRetailerConsignments(
            String orgIdHeader, Pageable pageable, Long warehouseId, Long materialId, String authToken);

    ResponseEntity<?> consumeConsignment(
            Long id, Double quantity, String orgIdHeader, String authToken);

    ResponseEntity<?> returnConsignment(
            Long id, Double quantity, String orgIdHeader, String authToken);

    ResponseEntity<?> receiveConsignment(
            Long id, Double quantity, String orgIdHeader, String authToken);

    ResponseEntity<?> getRetailerVmis(
            String orgIdHeader, Pageable pageable, Long warehouseId, Long materialId, String authToken);

    ResponseEntity<?> receiveVmi(Long id, Double quantity, String orgIdHeader, String authToken);

    // Invoice Endpoints
    ResponseEntity<?> createInvoice(String invoiceDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getInvoice(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllInvoices(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long purchaseOrderId,
            Long supplierId,
            String authToken);

    ResponseEntity<?> updateInvoice(Long id, String invoiceDto, String orgIdHeader, String authToken);

    ResponseEntity<?> transitionInvoiceStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken);

    // Three-Way Matching Endpoints
    ResponseEntity<?> performThreeWayMatch(
            Long purchaseOrderId, String orgIdHeader, String authToken);

    ResponseEntity<?> canInvoice(Long purchaseOrderId, String orgIdHeader, String authToken);

    ResponseEntity<?> getMatchingSummary(Long purchaseOrderId, String orgIdHeader, String authToken);

    ResponseEntity<?> validateInvoiceMatch(String invoiceDto, String orgIdHeader, String authToken);

    // Supplier Risk Monitoring Endpoints (FR-RET-024)
    ResponseEntity<?> createSupplierRiskMonitoring(
            String riskDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierRiskMonitoring(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierRiskMonitoringBySupplier(
            Long supplierId, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierRiskMonitoringByPartnership(
            Long partnershipId, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierRiskMonitoringByRiskLevel(
            String riskLevel, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierRiskMonitoringDueForReview(String orgIdHeader, String authToken);

    ResponseEntity<?> updateSupplierRiskMonitoring(
            Long id, String riskDto, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteSupplierRiskMonitoring(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierRiskSummary(Long supplierId, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierRiskMonitoringByCategory(
            Long supplierId, String riskCategory, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllSupplierRiskMonitoring(
            String orgIdHeader, Pageable pageable, String authToken);

    // Supplier Performance Endpoints
    ResponseEntity<?> createSupplierPerformance(
            String performanceDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierPerformance(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierPerformanceBySupplier(
            Long supplierId, String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getAllSupplierPerformance(
            String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getSupplierPerformanceByPeriod(
            String orgIdHeader,
            Pageable pageable,
            java.sql.Date startDate,
            java.sql.Date endDate,
            String authToken);

    ResponseEntity<?> getSupplierPerformanceBySupplierAndPeriod(
            Long supplierId,
            String orgIdHeader,
            Pageable pageable,
            java.sql.Date startDate,
            java.sql.Date endDate,
            String authToken);

    ResponseEntity<?> getSupplierPerformanceByTier(
            String orgIdHeader, Pageable pageable, String tier, String authToken);

    ResponseEntity<?> getLatestSupplierPerformance(
            Long supplierId, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierPerformanceSummaryByAccount(String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierPerformanceSummaryBySupplier(
            Long supplierId, String orgIdHeader, String authToken);

    ResponseEntity<?> calculateSupplierPerformance(
            Long supplierId,
            String orgIdHeader,
            java.sql.Date startDate,
            java.sql.Date endDate,
            String calculatedBy,
            String authToken);

    ResponseEntity<?> updateSupplierPerformance(
            Long id, String performanceDto, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteSupplierPerformance(Long id, String orgIdHeader, String authToken);

    // Supplier Contract Endpoints
    ResponseEntity<?> createSupplierContract(
            String contractDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierContract(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> checkActiveContract(
            Long retailerOrgId, String contractType, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierContractByNumber(
            String contractNumber, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllSupplierContracts(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long supplierId,
            String contractType,
            java.sql.Date effectiveStartDate,
            java.sql.Date effectiveEndDate,
            java.sql.Date expiryStartDate,
            java.sql.Date expiryEndDate,
            Boolean expiringOnly,
            java.sql.Date expiringBeforeDate,
            Boolean autoRenewalOnly,
            java.sql.Date autoRenewalBeforeDate,
            String authToken);

    ResponseEntity<?> getExpiringSupplierContracts(
            String orgIdHeader, java.sql.Date beforeDate, String authToken);

    ResponseEntity<?> getAutoRenewalSupplierContracts(
            String orgIdHeader, java.sql.Date beforeDate, String authToken);

    ResponseEntity<?> getActiveSupplierContractBySupplierAndDate(
            Long supplierId, String orgIdHeader, java.sql.Date date, String authToken);

    ResponseEntity<?> getSupplierContractSummary(String orgIdHeader, String authToken);

    ResponseEntity<?> updateSupplierContract(
            Long id, String contractDto, String orgIdHeader, String authToken);

    ResponseEntity<?> updateSupplierContractStatus(
            Long id, String status, String reason, String orgIdHeader, String authToken);

    ResponseEntity<?> uploadSupplierContractDocument(
            Long id,
            MultipartFile file,
            String documentName,
            String remarks,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> getSupplierContractDocument(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteSupplierContractDocument(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> uploadSupplierContractTextDocument(
            Long id, String body, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplierContractDocumentContent(
            Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> approveSupplierContract(
            Long id, String approvedBy, String orgIdHeader, String authToken);

    ResponseEntity<?> rejectSupplierContract(
            Long id, String rejectionReason, String orgIdHeader, String authToken);

    ResponseEntity<?> terminateSupplierContract(
            Long id, String reason, String orgIdHeader, String authToken);

    ResponseEntity<?> suspendSupplierContract(
            Long id, String reason, String orgIdHeader, String authToken);

    ResponseEntity<?> renewSupplierContract(
            Long id, java.sql.Date newExpiryDate, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteSupplierContract(Long id, String orgIdHeader, String authToken);

    // Shipment Endpoints (Consolidated - FR-RET-030 to FR-RET-034)
    ResponseEntity<?> createShipment(String shipmentDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getShipment(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllShipments(
            String orgIdHeader,
            Pageable pageable,
            String status,
            String mode,
            Long supplierId,
            Long warehouseId,
            java.sql.Timestamp startDate,
            java.sql.Timestamp endDate,
            String referenceType,
            String search,
            String authToken);

    ResponseEntity<?> getRetailerCoreShipments(
            String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> updateShipment(
            Long id, String shipmentDto, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteShipment(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> transitionShipmentStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken);

    ResponseEntity<?> addShipmentStop(
            Long shipmentId, String stopDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getShipmentStops(Long shipmentId, String orgIdHeader, String authToken);

    ResponseEntity<?> updateShipmentStop(
            Long shipmentId, Long stopId, String stopDto, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteShipmentStop(
            Long shipmentId, Long stopId, String orgIdHeader, String authToken);

    ResponseEntity<?> transitionShipmentStopStatus(
            Long shipmentId,
            Long stopId,
            String newStatus,
            String params,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> addTrackingEvent(
            Long shipmentId, String trackingDto, String orgIdHeader, String authToken);

    ResponseEntity<?> getTrackingEvents(
            Long shipmentId, String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getLatestTrackingEvent(Long shipmentId, String orgIdHeader, String authToken);

    ResponseEntity<?> uploadShipmentDocument(
            Long shipmentId,
            MultipartFile file,
            String documentType,
            String documentName,
            String remarks,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> getShipmentDocuments(Long shipmentId, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteShipmentDocument(
            Long shipmentId, Long documentId, String orgIdHeader, String authToken);

    ResponseEntity<?> updateFreightCost(
            Long shipmentId,
            Double estimatedCost,
            Double actualCost,
            String currency,
            String orgIdHeader,
            String authToken);

    ResponseEntity<?> searchShipments(
            String searchDto, String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getShipmentsRequiringAttention(
            String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getOverdueShipments(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> reviewDeliveredShipment(
            Long shipmentId, String review, String orgIdHeader, String authToken);

    ResponseEntity<?> getReviewedShipmentIds(String orgIdHeader, String authToken);

    ResponseEntity<?> getShipmentReviews(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getSupplierReviewSummary(String orgIdHeader, String authToken);

    ResponseEntity<?> getShipmentsByDateRange(
            java.sql.Timestamp startDate,
            java.sql.Timestamp endDate,
            String orgIdHeader,
            Pageable pageable,
            String authToken);

    // ABC Analysis (FR-RET-012) – consolidated single endpoint
    ResponseEntity<?> getAbcAnalysis(String category, String orgIdHeader, String authToken);

    // Freight Invoice (RET-P07) – consolidated
    ResponseEntity<?> createFreightInvoice(String dto, String orgIdHeader, String authToken);

    ResponseEntity<?> getFreightInvoice(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllFreightInvoices(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long shipmentId,
            Long logisticsOrgId,
            java.sql.Date issuedStart,
            java.sql.Date issuedEnd,
            java.sql.Date dueStart,
            java.sql.Date dueEnd,
            String pmsStatus,
            String authToken);

    ResponseEntity<?> updateFreightInvoice(Long id, String dto, String orgIdHeader, String authToken);

    ResponseEntity<?> transitionFreightInvoiceStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteFreightInvoice(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getFreightInvoiceSummary(String orgIdHeader, String authToken);

    ResponseEntity<?> handoffFreightInvoiceToPms(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getFreightInvoicePmsStatus(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> recordFreightDiscrepancy(
            Long id, String reason, java.math.BigDecimal amount, String orgIdHeader, String authToken);

    // Delivery Appointment (FR-RET-034) – consolidated
    ResponseEntity<?> createDeliveryAppointment(String dto, String orgIdHeader, String authToken);

    ResponseEntity<?> getDeliveryAppointment(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getAllDeliveryAppointments(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long warehouseId,
            Long shipmentId,
            java.sql.Timestamp fromDate,
            java.sql.Timestamp toDate,
            String authToken);

    ResponseEntity<?> updateDeliveryAppointment(
            Long id, String dto, String orgIdHeader, String authToken);

    ResponseEntity<?> transitionDeliveryAppointmentStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken);

    ResponseEntity<?> deleteDeliveryAppointment(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getDeliveryAppointmentSummary(String orgIdHeader, String authToken);

    // Retailer Analytics (RET-P08) – consolidated (FR-AN-001/002/003)
    ResponseEntity<?> getRetailerDashboard(String orgIdHeader, String authToken);

    ResponseEntity<?> getRetailerSpendAnalytics(
            String groupBy, String period, String orgIdHeader, String authToken);

    ResponseEntity<?> getSupplyChainVisibility(
            Long purchaseOrderId, String orgIdHeader, String authToken);

    // ASN / POD / Buyer Quotation passthroughs (Core P1)
    ResponseEntity<?> getAllAsns(String orgIdHeader, Pageable pageable, String authToken);

    ResponseEntity<?> getAsnByPurchaseOrder(Long poId, String orgIdHeader, String authToken);

    ResponseEntity<?> getAsnByPurchaseOrderNumber(
            String poNumber, String orgIdHeader, String authToken);

    ResponseEntity<?> getAsnByShipment(Long shipmentId, String orgIdHeader, String authToken);

    ResponseEntity<?> getShipmentPod(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> getQuotationsByBuyer(
            String orgIdHeader, String status, Pageable pageable, String authToken);

    ResponseEntity<?> getRetailerQuotation(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> acceptQuotation(Long id, String orgIdHeader, String authToken);

    ResponseEntity<?> rejectQuotation(Long id, String orgIdHeader, String authToken);

    // Finance analytics (suite finances pages)
    ResponseEntity<?> getRetailerFinanceSummary(String period, String orgIdHeader, String authToken);

    ResponseEntity<?> getRetailerFinanceTransactions(
            String kind,
            String status,
            String search,
            String from,
            String to,
            String orgIdHeader,
            Pageable pageable,
            String authToken);
}
