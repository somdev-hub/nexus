package com.nexus.iam.gateway.service.interfaces;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface CoreSupplierService {

    // Catalog
    ResponseEntity<?> createCatalog(String dto, String orgId, String authToken);

    ResponseEntity<?> getCatalog(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllCatalogs(
            String orgId,
            Pageable pageable,
            String status,
            String category,
            String family,
            String accessLevel,
            Boolean isPublished,
            String search,
            String authToken);

    ResponseEntity<?> updateCatalog(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> transitionCatalogStatus(
            Long id, String newStatus, String params, String orgId, String authToken);

    ResponseEntity<?> deleteCatalog(Long id, String orgId, String authToken);

    ResponseEntity<?> getCatalogSummary(String orgId, String authToken);

    // Variant
    ResponseEntity<?> createVariant(String dto, String orgId, String authToken);

    ResponseEntity<?> getVariant(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllVariants(
            String orgId,
            Pageable pageable,
            Long catalogId,
            String variantType,
            Long bomMaterialId,
            String authToken);

    ResponseEntity<?> updateVariant(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> deleteVariant(Long id, String orgId, String authToken);

    // Price Tier
    ResponseEntity<?> createPriceTier(String dto, String orgId, String authToken);

    ResponseEntity<?> getPriceTier(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllPriceTiers(
            String orgId,
            Pageable pageable,
            Long catalogId,
            String customerSegment,
            Long contractId,
            String authToken);

    ResponseEntity<?> updatePriceTier(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> deletePriceTier(Long id, String orgId, String authToken);

    ResponseEntity<?> getPriceForQuantity(
            Long catalogId, Double quantity, String customerSegment, String orgId, String authToken);

    // Digital Asset
    ResponseEntity<?> createDigitalAsset(String dto, String orgId, String authToken);

    ResponseEntity<?> getDigitalAsset(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllDigitalAssets(
            String orgId, Pageable pageable, Long catalogId, String assetType, String authToken);

    ResponseEntity<?> deleteDigitalAsset(Long id, String orgId, String authToken);

    ResponseEntity<?> uploadDigitalAssetFile(
            Long id,
            org.springframework.web.multipart.MultipartFile file,
            String orgId,
            String authToken);

    // Capacity
    ResponseEntity<?> createCapacity(String dto, String orgId, String authToken);

    ResponseEntity<?> getCapacity(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllCapacities(
            String orgId, Pageable pageable, String productLine, String shift, String authToken);

    ResponseEntity<?> updateCapacity(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> deleteCapacity(Long id, String orgId, String authToken);

    ResponseEntity<?> getCapacitySummary(String orgId, String authToken);

    ResponseEntity<?> checkCapacityAvailability(
            Long catalogId,
            Long variantId,
            Double quantity,
            String periodStart,
            String periodEnd,
            String orgId,
            String authToken);

    // ATP
    ResponseEntity<?> getAtpForCatalog(
            Long catalogId, Double quantity, String orgId, String authToken);

    ResponseEntity<?> getAtpForProductLine(String productLine, String orgId, String authToken);

    // Orders
    ResponseEntity<?> getSupplierOrder(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllSupplierOrders(
            String orgId,
            Pageable pageable,
            String status,
            String poNumber,
            Long buyerOrgId,
            String authToken);

    ResponseEntity<?> acknowledgeOrder(
            Long id, String orgId, String confirmedDeliveryDate, String notes, String authToken);

    ResponseEntity<?> updateOrderFulfillment(Long id, String updates, String orgId, String authToken);

    ResponseEntity<?> createPartialShipment(
            Long purchaseOrderId, String dto, String orgId, String authToken);

    ResponseEntity<?> getOrderSummary(String orgId, String authToken);

    // Quality Certificate
    ResponseEntity<?> createQualityCert(String dto, String orgId, String authToken);

    ResponseEntity<?> getQualityCert(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllQualityCerts(
            String orgId,
            Pageable pageable,
            Long poId,
            Long catalogId,
            String certType,
            String authToken);

    ResponseEntity<?> deleteQualityCert(Long id, String orgId, String authToken);

    // Quotation
    ResponseEntity<?> createQuotation(String dto, String orgId, String authToken);

    ResponseEntity<?> getQuotation(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllQuotations(
            String orgId,
            Pageable pageable,
            String status,
            Long buyerOrgId,
            String quotationNumber,
            String authToken);

    ResponseEntity<?> updateQuotation(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> transitionQuotation(
            Long id, String newStatus, String params, String orgId, String authToken);

    ResponseEntity<?> convertQuotation(Long id, String orgId, String authToken);

    ResponseEntity<?> deleteQuotation(Long id, String orgId, String authToken);

    ResponseEntity<?> getQuotationSummary(String orgId, String authToken);

    // Forecast
    ResponseEntity<?> createForecast(String dto, String orgId, String authToken);

    ResponseEntity<?> getForecast(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllForecasts(String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> updateForecast(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> transitionForecast(Long id, String newStatus, String orgId, String authToken);

    ResponseEntity<?> deleteForecast(Long id, String orgId, String authToken);

    // Customer Portal
    ResponseEntity<?> getCustomerOrders(
            Long buyerOrgId, String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getCustomerSummary(Long buyerOrgId, String orgId, String authToken);

    // Account Health
    ResponseEntity<?> getAccountHealth(Long buyerOrgId, String orgId, String authToken);

    ResponseEntity<?> getAllAccountHealth(String orgId, String authToken);

    ResponseEntity<?> getAccountHealthSummary(String orgId, String authToken);

    // Consignment
    ResponseEntity<?> createConsignment(String dto, String orgId, String authToken);

    ResponseEntity<?> getConsignment(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllConsignments(String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> adjustConsignment(
            Long id, Double quantity, String reason, String orgId, String authToken);

    ResponseEntity<?> updateConsignment(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> deleteConsignment(Long id, String orgId, String authToken);

    ResponseEntity<?> fillConsignment(Long id, String body, String orgId, String authToken);

    ResponseEntity<?> getConsignmentSummary(String orgId, String authToken);

    // VMI
    ResponseEntity<?> createVmi(String dto, String orgId, String authToken);

    ResponseEntity<?> getVmi(Long id, String orgId, String authToken);

    ResponseEntity<?> getAllVmi(String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> updateVmi(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> deleteVmi(Long id, String orgId, String authToken);

    ResponseEntity<?> triggerVmiReplenish(Long id, String orgId, String authToken);

    ResponseEntity<?> getVmiSuggestions(String orgId, String authToken);

    // Analytics
    ResponseEntity<?> getSupplierDashboard(String orgId, String authToken);

    // Partnership Invitations (mirrors retailer invitation routes, same core URLs)
    ResponseEntity<?> createPartnershipInvitation(
            String invitationDto, String orgId, String authToken);

    ResponseEntity<?> respondToPartnershipInvitation(
            Long id, String responseDto, String orgId, String authToken);

    ResponseEntity<?> getPartnershipInvitation(Long id, String orgId, String authToken);

    ResponseEntity<?> getSentPartnershipInvitations(
            String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getReceivedPartnershipInvitations(
            String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getPendingPartnershipInvitations(
            String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> withdrawPartnershipInvitation(Long id, String orgId, String authToken);

    // ASN / POD passthroughs (Core P1)
    ResponseEntity<?> getAsnByPurchaseOrder(Long poId, String orgId, String authToken);

    ResponseEntity<?> getAsnByPurchaseOrderNumber(String poNumber, String orgId, String authToken);

    ResponseEntity<?> getShipmentPod(Long shipmentId, String orgId, String authToken);

    // Partnerships visible to this org (primary OR secondary side)
    ResponseEntity<?> getAllPartnerships(String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> updatePartnership(
            Long id, String partnershipDto, String orgId, String authToken);

    ResponseEntity<?> updatePartnershipStatus(Long id, String body, String orgId, String authToken);

    // Supplier contracts shared with this supplier org (countersign flow)
    ResponseEntity<?> getSupplierContracts(String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getSupplierContract(Long id, String orgId, String authToken);

    ResponseEntity<?> approveSupplierContract(
            Long id, String decidedBy, String orgId, String authToken);

    ResponseEntity<?> rejectSupplierContract(
            Long id, String comments, String decidedBy, String orgId, String authToken);

    ResponseEntity<?> requestSupplierContractAmendments(
            Long id, String comments, String decidedBy, String orgId, String authToken);

    ResponseEntity<?> getSupplierContractDocumentContent(Long id, String orgId, String authToken);

    // Shared goods receipts (retailer sends GRs for validation/invoicing)
    ResponseEntity<?> getSupplierGoodsReceipts(
            String status, String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getSupplierGoodsReceipt(Long id, String orgId, String authToken);

    // Supplier-raised invoicing (supplier builds + submits, retailer reviews)
    ResponseEntity<?> createSupplierInvoice(String dto, String orgId, String authToken);

    ResponseEntity<?> getSupplierInvoice(Long id, String orgId, String authToken);

    ResponseEntity<?> getSupplierInvoices(
            String status, Long purchaseOrderId, String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> updateSupplierInvoice(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> transitionSupplierInvoice(
            Long id, String newStatus, String params, String orgId, String authToken);

    // Supplier-owned delivery: logistics marketplace + shipment handover
    ResponseEntity<?> getAvailableLogistics(
            String search, String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getSupplierLogisticsPartnerships(
            String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> createLogisticsProposal(String dto, String orgId, String authToken);

    ResponseEntity<?> getSupplierShipments(
            String status, String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getSupplierCoreShipments(String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> updateCoreShipment(Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> transitionCoreShipmentStatus(
            Long id, String newStatus, String params, String orgId, String authToken);

    ResponseEntity<?> handoverShipment(Long shipmentId, String dto, String orgId, String authToken);

    // Long-term quotation review + private routes + termination
    ResponseEntity<?> getLogisticsQuotations(
            String status, String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> getLogisticsQuotation(Long id, String orgId, String authToken);

    ResponseEntity<?> respondToLogisticsQuotation(
            Long id, String dto, String orgId, String authToken);

    ResponseEntity<?> getMyPrivateRoutes(String orgId, Pageable pageable, String authToken);

    ResponseEntity<?> terminateLogisticsPartnership(
            Long id, String dto, String orgId, String authToken);

    // Supplier live tracking (same simulation as the logistics board)
    ResponseEntity<?> getSupplierShipmentPosition(Long shipmentId, String orgId, String authToken);

    ResponseEntity<?> getSupplierShipmentEta(Long shipmentId, String orgId, String authToken);

    // Finance analytics + logistics settlement (suite finances pages)
    ResponseEntity<?> getSupplierFinanceSummary(String period, String orgId, String authToken);

    ResponseEntity<?> getSupplierFinanceTransactions(
            String kind,
            String status,
            String search,
            String from,
            String to,
            String orgId,
            Pageable pageable,
            String authToken);

    ResponseEntity<?> getBillingOpenTrips(Long partnershipId, String orgId, String authToken);

    ResponseEntity<?> getBillingStatements(Long partnershipId, String orgId, String authToken);

    ResponseEntity<?> createBillingQuote(String dto, String orgId, String authToken);

    ResponseEntity<?> getBillingQuote(String quoteRef, String orgId, String authToken);

    ResponseEntity<?> markBillingQuotePaid(String dto, String orgId, String authToken);
}
