package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.CoreSupplierService;
import com.nexus.iam.utils.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/iam/core/supplier")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CoreSupplierController {

    private final CoreSupplierService supplierService;

    // Catalog
    @PostMapping("/catalog/create")
    public ResponseEntity<?> createCatalog(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createCatalog(dto, org, auth);
    }

    @GetMapping("/catalog/{id}")
    public ResponseEntity<?> getCatalog(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getCatalog(id, org, auth);
    }

    @GetMapping("/catalog/all")
    public ResponseEntity<?> getAllCatalogs(
            @RequestParam(required = false) String search,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String family,
            @RequestParam(required = false) String accessLevel,
            @RequestParam(required = false) Boolean isPublished,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllCatalogs(
                org, p, status, category, family, accessLevel, isPublished, search, auth);
    }

    @PutMapping("/catalog/{id}/update")
    public ResponseEntity<?> updateCatalog(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateCatalog(id, dto, org, auth);
    }

    @PutMapping("/catalog/{id}/status")
    public ResponseEntity<?> transitionCatalog(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.transitionCatalogStatus(id, newStatus, params, org, auth);
    }

    @DeleteMapping("/catalog/{id}")
    public ResponseEntity<?> deleteCatalog(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteCatalog(id, org, auth);
    }

    @GetMapping("/catalog/summary")
    public ResponseEntity<?> catalogSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getCatalogSummary(org, auth);
    }

    // Variant
    @PostMapping("/variants/create")
    public ResponseEntity<?> createVariant(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createVariant(dto, org, auth);
    }

    @GetMapping("/variants/{id}")
    public ResponseEntity<?> getVariant(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getVariant(id, org, auth);
    }

    @GetMapping("/variants/all")
    public ResponseEntity<?> getAllVariants(
            @RequestParam(required = false) Long bomMaterialId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) Long catalogId,
            @RequestParam(required = false) String variantType,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllVariants(org, p, catalogId, variantType, bomMaterialId, auth);
    }

    @DeleteMapping("/variants/{id}")
    public ResponseEntity<?> deleteVariant(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteVariant(id, org, auth);
    }

    // Price Tier
    @PostMapping("/price-tiers/create")
    public ResponseEntity<?> createPriceTier(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createPriceTier(dto, org, auth);
    }

    @GetMapping("/price-tiers/{id}")
    public ResponseEntity<?> getPriceTier(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getPriceTier(id, org, auth);
    }

    @GetMapping("/price-tiers/all")
    public ResponseEntity<?> getAllPriceTiers(
            @RequestParam(required = false) Long contractId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) Long catalogId,
            @RequestParam(required = false) String customerSegment,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllPriceTiers(org, p, catalogId, customerSegment, contractId, auth);
    }

    @DeleteMapping("/price-tiers/{id}")
    public ResponseEntity<?> deletePriceTier(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deletePriceTier(id, org, auth);
    }

    @PutMapping("/price-tiers/{id}/update")
    public ResponseEntity<?> updatePriceTier(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updatePriceTier(id, dto, org, auth);
    }

    @GetMapping("/price-tiers/price-for-quantity")
    public ResponseEntity<?> getPriceForQty(
            @RequestParam Long catalogId,
            @RequestParam Double quantity,
            @RequestParam(required = false) String customerSegment,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getPriceForQuantity(catalogId, quantity, customerSegment, org, auth);
    }

    // Digital Asset
    @PostMapping("/digital-assets/create")
    public ResponseEntity<?> createAsset(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createDigitalAsset(dto, org, auth);
    }

    @GetMapping("/digital-assets/{id}")
    public ResponseEntity<?> getAsset(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getDigitalAsset(id, org, auth);
    }

    @GetMapping("/digital-assets/all")
    public ResponseEntity<?> getAllAssets(
            @RequestParam(required = false) String assetType,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) Long catalogId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllDigitalAssets(org, p, catalogId, assetType, auth);
    }

    @DeleteMapping("/digital-assets/{id}")
    public ResponseEntity<?> deleteAsset(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteDigitalAsset(id, org, auth);
    }

    @PostMapping("/digital-assets/{id}/file")
    public ResponseEntity<?> uploadAssetFile(
            @PathVariable Long id,
            @RequestParam(value = "file", required = false)
            org.springframework.web.multipart.MultipartFile file,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(
                            Map.of(
                                    "error",
                                    "File is required to add a digital asset. Only JPG, PNG and PDF files are allowed."));
        }
        return supplierService.uploadDigitalAssetFile(id, file, org, auth);
    }

    // Capacity
    @PostMapping("/capacity/create")
    public ResponseEntity<?> createCap(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createCapacity(dto, org, auth);
    }

    @GetMapping("/capacity/{id}")
    public ResponseEntity<?> getCap(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getCapacity(id, org, auth);
    }

    @GetMapping("/capacity/all")
    public ResponseEntity<?> getAllCaps(
            @RequestParam(required = false) String shift,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) String productLine,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllCapacities(org, p, productLine, shift, auth);
    }

    @GetMapping("/capacity/summary")
    public ResponseEntity<?> capSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getCapacitySummary(org, auth);
    }

    @GetMapping("/capacity/availability")
    public ResponseEntity<?> capAvailability(
            @RequestParam Long catalogId,
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) Double quantity,
            @RequestParam(required = false) String periodStart,
            @RequestParam(required = false) String periodEnd,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.checkCapacityAvailability(
                catalogId, variantId, quantity, periodStart, periodEnd, org, auth);
    }

    @PutMapping("/capacity/{id}/update")
    public ResponseEntity<?> updateCap(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateCapacity(id, dto, org, auth);
    }

    @DeleteMapping("/capacity/{id}")
    public ResponseEntity<?> deleteCap(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteCapacity(id, org, auth);
    }

    // ATP
    @GetMapping("/atp/catalog/{catalogId}")
    public ResponseEntity<?> getAtp(
            @PathVariable Long catalogId,
            @RequestParam(required = false) Double requestedQuantity,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAtpForCatalog(catalogId, requestedQuantity, org, auth);
    }

    @GetMapping("/atp/product-line")
    public ResponseEntity<?> getAtpPL(
            @RequestParam(required = false) String productLine,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAtpForProductLine(productLine, org, auth);
    }

    // Orders
    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrder(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierOrder(id, org, auth);
    }

    @GetMapping("/orders/all")
    public ResponseEntity<?> getAllOrders(
            @RequestParam(required = false) Long buyerOrgId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String poNumber,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllSupplierOrders(org, p, status, poNumber, buyerOrgId, auth);
    }

    @PutMapping("/orders/{id}/acknowledge")
    public ResponseEntity<?> ackOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String confirmedDeliveryDate,
            @RequestParam(required = false) String notes,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.acknowledgeOrder(id, org, confirmedDeliveryDate, notes, auth);
    }

    @PutMapping("/orders/{id}/fulfillment")
    public ResponseEntity<?> updateFulfill(
            @PathVariable Long id,
            @RequestBody String updates,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateOrderFulfillment(id, updates, org, auth);
    }

    @PostMapping("/orders/{purchaseOrderId}/partial-shipment")
    public ResponseEntity<?> createPartial(
            @PathVariable Long purchaseOrderId,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createPartialShipment(purchaseOrderId, dto, org, auth);
    }

    @GetMapping("/orders/summary")
    public ResponseEntity<?> orderSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getOrderSummary(org, auth);
    }

    // Quality
    @PostMapping("/quality-certificates/create")
    public ResponseEntity<?> createQC(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createQualityCert(dto, org, auth);
    }

    @GetMapping("/quality-certificates/{id}")
    public ResponseEntity<?> getQC(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getQualityCert(id, org, auth);
    }

    @GetMapping("/quality-certificates/all")
    public ResponseEntity<?> getAllQC(
            @RequestParam(required = false) String certificateType,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) Long purchaseOrderId,
            @RequestParam(required = false) Long catalogId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllQualityCerts(
                org, p, purchaseOrderId, catalogId, certificateType, auth);
    }

    @DeleteMapping("/quality-certificates/{id}")
    public ResponseEntity<?> delQC(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteQualityCert(id, org, auth);
    }

    // Quotation
    @PostMapping("/quotations/create")
    public ResponseEntity<?> createQ(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createQuotation(dto, org, auth);
    }

    @GetMapping("/quotations/{id}")
    public ResponseEntity<?> getQ(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getQuotation(id, org, auth);
    }

    @GetMapping("/quotations/all")
    public ResponseEntity<?> getAllQ(
            @RequestParam(required = false) String quotationNumber,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @PageableDefault(size = 20) Pageable p,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long buyerOrgId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllQuotations(org, p, status, buyerOrgId, quotationNumber, auth);
    }

    @PutMapping("/quotations/{id}/update")
    public ResponseEntity<?> updateQ(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateQuotation(id, dto, org, auth);
    }

    @PutMapping("/quotations/{id}/status")
    public ResponseEntity<?> transQ(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.transitionQuotation(id, newStatus, params, org, auth);
    }

    @PostMapping("/quotations/{id}/convert-to-order")
    public ResponseEntity<?> convQ(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.convertQuotation(id, org, auth);
    }

    @DeleteMapping("/quotations/{id}")
    public ResponseEntity<?> deleteQ(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteQuotation(id, org, auth);
    }

    @GetMapping("/quotations/summary")
    public ResponseEntity<?> qSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getQuotationSummary(org, auth);
    }

    // Forecast
    @PostMapping("/forecasts/create")
    public ResponseEntity<?> createF(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createForecast(dto, org, auth);
    }

    @GetMapping("/forecasts/{id}")
    public ResponseEntity<?> getF(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getForecast(id, org, auth);
    }

    @GetMapping("/forecasts/all")
    public ResponseEntity<?> getAllF(
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllForecasts(org, p, auth);
    }

    @DeleteMapping("/forecasts/{id}")
    public ResponseEntity<?> delF(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteForecast(id, org, auth);
    }

    @PutMapping("/forecasts/{id}/update")
    public ResponseEntity<?> updateF(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateForecast(id, dto, org, auth);
    }

    @PutMapping("/forecasts/{id}/status")
    public ResponseEntity<?> transitionF(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.transitionForecast(id, newStatus, org, auth);
    }

    // Customer Portal
    @GetMapping("/customer-portal/orders")
    public ResponseEntity<?> custOrders(
            @RequestParam(required = false) Long buyerOrgId,
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getCustomerOrders(buyerOrgId, org, p, auth);
    }

    @GetMapping("/customer-portal/summary")
    public ResponseEntity<?> custSummary(
            @RequestParam(required = false) Long buyerOrgId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getCustomerSummary(buyerOrgId, org, auth);
    }

    // Account Health
    @GetMapping("/account-health/{buyerOrgId}")
    public ResponseEntity<?> accHealth(
            @PathVariable Long buyerOrgId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAccountHealth(buyerOrgId, org, auth);
    }

    @GetMapping("/account-health/all")
    public ResponseEntity<?> allHealth(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllAccountHealth(org, auth);
    }

    @GetMapping("/account-health/summary")
    public ResponseEntity<?> healthSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAccountHealthSummary(org, auth);
    }

    // Consignment
    @PostMapping("/consignment/create")
    public ResponseEntity<?> createCons(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createConsignment(dto, org, auth);
    }

    @GetMapping("/consignment/{id}")
    public ResponseEntity<?> getCons(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getConsignment(id, org, auth);
    }

    @GetMapping("/consignment/all")
    public ResponseEntity<?> getAllCons(
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllConsignments(org, p, auth);
    }

    @GetMapping("/consignment/summary")
    public ResponseEntity<?> consSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getConsignmentSummary(org, auth);
    }

    @PutMapping("/consignment/{id}/update")
    public ResponseEntity<?> updateConsignment(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateConsignment(id, dto, org, auth);
    }

    @PostMapping("/consignment/{id}/adjust")
    public ResponseEntity<?> adjustCons(
            @PathVariable Long id,
            @RequestParam Double quantity,
            @RequestParam(required = false) String reason,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.adjustConsignment(id, quantity, reason, org, auth);
    }

    @DeleteMapping("/consignment/{id}")
    public ResponseEntity<?> deleteCons(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteConsignment(id, org, auth);
    }

    @PostMapping("/consignment/{id}/fill")
    public ResponseEntity<?> fillConsignment(
            @PathVariable Long id,
            @RequestBody(required = false) String body,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.fillConsignment(id, body == null ? "{}" : body, org, auth);
    }

    // VMI
    @PostMapping("/vmi/create")
    public ResponseEntity<?> createVmi(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createVmi(dto, org, auth);
    }

    @GetMapping("/vmi/{id}")
    public ResponseEntity<?> getVmi(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getVmi(id, org, auth);
    }

    @GetMapping("/vmi/all")
    public ResponseEntity<?> getAllVmi(
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllVmi(org, p, auth);
    }

    @GetMapping("/vmi/replenishment-suggestions")
    public ResponseEntity<?> vmiSug(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getVmiSuggestions(org, auth);
    }

    @PutMapping("/vmi/{id}/update")
    public ResponseEntity<?> updateVmi(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateVmi(id, dto, org, auth);
    }

    @DeleteMapping("/vmi/{id}")
    public ResponseEntity<?> deleteVmi(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.deleteVmi(id, org, auth);
    }

    @PostMapping("/vmi/{id}/replenish")
    public ResponseEntity<?> replenishVmi(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.triggerVmiReplenish(id, org, auth);
    }

    // Analytics
    @GetMapping("/analytics/dashboard")
    public ResponseEntity<?> dashboard(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierDashboard(org, auth);
    }

    // Partnership Invitations (mirrors retailer invitation routes, same core URLs)
    @PostMapping("/partnership-invitations/create")
    public ResponseEntity<?> createPartnershipInvitation(
            @RequestBody String invitationDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createPartnershipInvitation(invitationDto, org, auth);
    }

    @PutMapping("/partnership-invitations/{id}/respond")
    public ResponseEntity<?> respondToPartnershipInvitation(
            @PathVariable Long id,
            @RequestBody String responseDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.respondToPartnershipInvitation(id, responseDto, org, auth);
    }

    @GetMapping("/partnership-invitations/{id}")
    public ResponseEntity<?> getPartnershipInvitation(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getPartnershipInvitation(id, org, auth);
    }

    @GetMapping("/partnership-invitations/sent")
    public ResponseEntity<?> getSentPartnershipInvitations(
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSentPartnershipInvitations(org, p, auth);
    }

    @GetMapping("/partnership-invitations/received")
    public ResponseEntity<?> getReceivedPartnershipInvitations(
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getReceivedPartnershipInvitations(org, p, auth);
    }

    @GetMapping("/partnership-invitations/pending")
    public ResponseEntity<?> getPendingPartnershipInvitations(
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getPendingPartnershipInvitations(org, p, auth);
    }

    @PutMapping("/partnership-invitations/{id}/withdraw")
    public ResponseEntity<?> withdrawPartnershipInvitation(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.withdrawPartnershipInvitation(id, org, auth);
    }

    // ASN / POD passthroughs (Core P1)
    @GetMapping("/asn/purchase-order/{poId}")
    public ResponseEntity<?> getAsnByPurchaseOrder(
            @PathVariable Long poId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAsnByPurchaseOrder(poId, org, auth);
    }

    @GetMapping("/asn/purchase-order-number/{poNumber}")
    public ResponseEntity<?> getAsnByPurchaseOrderNumber(
            @PathVariable String poNumber,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAsnByPurchaseOrderNumber(poNumber, org, auth);
    }

    @GetMapping("/shipments/{shipmentId}/pod")
    public ResponseEntity<?> getShipmentPod(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getShipmentPod(shipmentId, org, auth);
    }

    @GetMapping("/partnerships/all")
    public ResponseEntity<?> getAllPartnerships(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAllPartnerships(org, pageable, auth);
    }

    @PutMapping("/partnerships/{id}/update")
    public ResponseEntity<?> updatePartnership(
            @PathVariable Long id,
            @RequestBody String partnershipDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updatePartnership(id, partnershipDto, org, auth);
    }

    @PostMapping("/partnerships/{id}/status")
    public ResponseEntity<?> updatePartnershipStatus(
            @PathVariable Long id,
            @RequestBody String statusDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updatePartnershipStatus(id, statusDto, org, auth);
    }

    // Supplier contracts shared with this supplier org (countersign flow)
    @GetMapping("/contracts/all")
    public ResponseEntity<?> getSupplierContracts(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierContracts(org, pageable, auth);
    }

    @GetMapping("/contracts/{id}")
    public ResponseEntity<?> getSupplierContract(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierContract(id, org, auth);
    }

    @PostMapping("/contracts/{id}/approve")
    public ResponseEntity<?> approveSupplierContract(
            @PathVariable Long id,
            @RequestParam(required = false) String decidedBy,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.approveSupplierContract(id, decidedBy, org, auth);
    }

    @PostMapping("/contracts/{id}/reject")
    public ResponseEntity<?> rejectSupplierContract(
            @PathVariable Long id,
            @RequestParam String comments,
            @RequestParam(required = false) String decidedBy,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.rejectSupplierContract(id, comments, decidedBy, org, auth);
    }

    @PostMapping("/contracts/{id}/request-amendments")
    public ResponseEntity<?> requestSupplierContractAmendments(
            @PathVariable Long id,
            @RequestParam String comments,
            @RequestParam(required = false) String decidedBy,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.requestSupplierContractAmendments(id, comments, decidedBy, org, auth);
    }

    @GetMapping("/contracts/{id}/document-content")
    public ResponseEntity<?> getSupplierContractDocumentContent(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierContractDocumentContent(id, org, auth);
    }

    // Shared goods receipts (retailer sends GRs for validation/invoicing)
    @GetMapping("/orders/goods-receipts/all")
    public ResponseEntity<?> getSupplierGoodsReceipts(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierGoodsReceipts(status, org, p, auth);
    }

    @GetMapping("/orders/goods-receipts/{id}")
    public ResponseEntity<?> getSupplierGoodsReceipt(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierGoodsReceipt(id, org, auth);
    }

    // Supplier-raised invoicing (supplier builds + submits, retailer reviews)
    @PostMapping("/invoices/add")
    public ResponseEntity<?> createSupplierInvoice(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createSupplierInvoice(dto, org, auth);
    }

    @GetMapping("/invoices/{id}")
    public ResponseEntity<?> getSupplierInvoice(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierInvoice(id, org, auth);
    }

    @GetMapping("/invoices/all")
    public ResponseEntity<?> getSupplierInvoices(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long purchaseOrderId,
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierInvoices(status, purchaseOrderId, org, p, auth);
    }

    @PutMapping("/invoices/{id}/update")
    public ResponseEntity<?> updateSupplierInvoice(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateSupplierInvoice(id, dto, org, auth);
    }

    @PutMapping("/invoices/{id}/transition")
    public ResponseEntity<?> transitionSupplierInvoice(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.transitionSupplierInvoice(id, newStatus, params, org, auth);
    }

    // Supplier-owned delivery: logistics marketplace + shipment handover
    @GetMapping("/logistics-marketplace/available")
    public ResponseEntity<?> getAvailableLogistics(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getAvailableLogistics(search, org, p, auth);
    }

    @GetMapping("/logistics-marketplace/partnerships")
    public ResponseEntity<?> getSupplierLogisticsPartnerships(
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierLogisticsPartnerships(org, p, auth);
    }

    @PostMapping("/logistics-marketplace/proposals")
    public ResponseEntity<?> createLogisticsProposal(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createLogisticsProposal(dto, org, auth);
    }

    @GetMapping("/core-shipments")
    public ResponseEntity<?> getSupplierCoreShipments(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierCoreShipments(org, pageable, auth);
    }

    @PutMapping("/core-shipments/{id}")
    public ResponseEntity<?> updateCoreShipment(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.updateCoreShipment(id, dto, org, auth);
    }

    @PutMapping("/core-shipments/{id}/status")
    public ResponseEntity<?> transitionCoreShipmentStatus(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.transitionCoreShipmentStatus(id, newStatus, params, org, auth);
    }

    @GetMapping("/logistics-marketplace/shipments")
    public ResponseEntity<?> getSupplierShipments(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierShipments(status, org, p, auth);
    }

    @PostMapping("/logistics-marketplace/shipments/{shipmentId}/handover")
    public ResponseEntity<?> handoverShipment(
            @PathVariable Long shipmentId,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.handoverShipment(shipmentId, dto, org, auth);
    }

    @GetMapping("/logistics-marketplace/shipments/{shipmentId}/position")
    public ResponseEntity<?> getSupplierShipmentPosition(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierShipmentPosition(shipmentId, org, auth);
    }

    @GetMapping("/logistics-marketplace/shipments/{shipmentId}/eta")
    public ResponseEntity<?> getSupplierShipmentEta(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierShipmentEta(shipmentId, org, auth);
    }

    @GetMapping("/logistics-marketplace/quotations")
    public ResponseEntity<?> getLogisticsQuotations(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getLogisticsQuotations(status, org, p, auth);
    }

    @GetMapping("/logistics-marketplace/quotations/{id}")
    public ResponseEntity<?> getLogisticsQuotation(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getLogisticsQuotation(id, org, auth);
    }

    @PostMapping("/logistics-marketplace/quotations/{id}/respond")
    public ResponseEntity<?> respondToLogisticsQuotation(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.respondToLogisticsQuotation(id, dto, org, auth);
    }

    @GetMapping("/logistics-marketplace/my-routes")
    public ResponseEntity<?> getMyPrivateRoutes(
            @PageableDefault(size = 50) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getMyPrivateRoutes(org, p, auth);
    }

    @PostMapping("/logistics-marketplace/partnerships/{id}/terminate")
    public ResponseEntity<?> terminateLogisticsPartnership(
            @PathVariable Long id,
            @RequestBody(required = false) String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.terminateLogisticsPartnership(id, dto, org, auth);
    }

    // Finance analytics + logistics settlement (suite finances pages)
    @GetMapping("/finance/summary")
    public ResponseEntity<?> getFinanceSummary(
            @RequestParam(required = false) String period,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierFinanceSummary(period, org, auth);
    }

    @GetMapping("/finance/transactions")
    public ResponseEntity<?> getFinanceTransactions(
            @RequestParam(required = false) String kind,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @PageableDefault(size = 20) Pageable p,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getSupplierFinanceTransactions(
                kind, status, search, from, to, org, p, auth);
    }

    @GetMapping("/billing/open-trips")
    public ResponseEntity<?> getBillingOpenTrips(
            @RequestParam Long partnershipId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getBillingOpenTrips(partnershipId, org, auth);
    }

    @GetMapping("/billing/statements")
    public ResponseEntity<?> getBillingStatements(
            @RequestParam Long partnershipId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getBillingStatements(partnershipId, org, auth);
    }

    @PostMapping("/billing/quotes")
    public ResponseEntity<?> createBillingQuote(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.createBillingQuote(dto, org, auth);
    }

    @GetMapping("/billing/quotes/{quoteRef}")
    public ResponseEntity<?> getBillingQuote(
            @PathVariable String quoteRef,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.getBillingQuote(quoteRef, org, auth);
    }

    @PostMapping("/billing/mark-paid")
    public ResponseEntity<?> markBillingQuotePaid(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return supplierService.markBillingQuotePaid(dto, org, auth);
    }
}
