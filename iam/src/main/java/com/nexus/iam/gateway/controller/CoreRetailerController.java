package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.CoreRetailerService;
import com.nexus.iam.utils.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Core Retailer Controller
 *
 * <p>Handles retailer-specific Core module APIs through IAM gateway. Frontend calls these endpoints
 * for retailer operations.
 */
@Slf4j
@RestController
@RequestMapping("/iam/core/retailer")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CoreRetailerController {

    private final CoreRetailerService coreRetailerService;

    @PostMapping("/products/add")
    public ResponseEntity<?> addProduct(
            @RequestBody String productDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addProduct(productDto, orgIdHeader, authToken);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProduct(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getProduct(id, orgIdHeader, authToken);
    }

    @GetMapping("/products/all")
    public ResponseEntity<?> getAllProducts(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllProducts(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/catalog/browse")
    public ResponseEntity<?> browseSupplierCatalog(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String family,
            @RequestParam(required = false) Long supplierOrgId,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.browseSupplierCatalog(
                search, category, family, supplierOrgId, orgIdHeader, pageable, authToken);
    }

    @PutMapping("/products/{id}/update")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody String productDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateProduct(id, productDto, orgIdHeader, authToken);
    }

    @DeleteMapping("/products/{id}/delete")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteProduct(id, orgIdHeader, authToken);
    }

    @PostMapping("/materials/add")
    public ResponseEntity<?> addMaterial(
            @RequestBody String materialDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addMaterial(materialDto, orgIdHeader, authToken);
    }

    @GetMapping("/materials/{id}")
    public ResponseEntity<?> getMaterial(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getMaterial(id, orgIdHeader, authToken);
    }

    @GetMapping("/materials/all")
    public ResponseEntity<?> getAllMaterials(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllMaterials(orgIdHeader, pageable, authToken);
    }

    @PostMapping("/warehouses/add")
    public ResponseEntity<?> addWarehouse(
            @RequestBody String warehouseDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addWarehouse(warehouseDto, orgIdHeader, authToken);
    }

    @GetMapping("/warehouses/{id}")
    public ResponseEntity<?> getWarehouse(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getWarehouse(id, orgIdHeader, authToken);
    }

    @GetMapping("/warehouses/all")
    public ResponseEntity<?> getAllWarehouses(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllWarehouses(orgIdHeader, pageable, authToken);
    }

    @PostMapping("/warehouses/capacity")
    public ResponseEntity<?> setProductionCapacity(
            @RequestParam Double capacity,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.setProductionCapacity(capacity, orgIdHeader, authToken);
    }

    @PostMapping("/orders/add")
    public ResponseEntity<?> addOrder(
            @RequestBody String orderDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addOrder(orderDto, orgIdHeader, authToken);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrder(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getOrder(id, orgIdHeader, authToken);
    }

    @GetMapping("/orders/all")
    public ResponseEntity<?> getAllOrders(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllOrders(orgIdHeader, pageable, authToken);
    }

    @PostMapping("/partnerships/add")
    public ResponseEntity<?> addPartnership(
            @RequestBody String partnershipDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addPartnership(partnershipDto, orgIdHeader, authToken);
    }

    @GetMapping("/partnerships/{id}")
    public ResponseEntity<?> getPartnership(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getPartnership(id, orgIdHeader, authToken);
    }

    @GetMapping("/partnerships/all")
    public ResponseEntity<?> getAllPartnerships(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestParam(required = false) String partnershipType,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllPartnerships(
                orgIdHeader, pageable, partnershipType, authToken);
    }

    @GetMapping("/partnerships/status/{status}")
    public ResponseEntity<?> getPartnershipsByStatus(
            @PathVariable String status,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getPartnershipsByStatus(status, orgIdHeader, pageable, authToken);
    }

    @GetMapping("/partnerships/active")
    public ResponseEntity<?> getActivePartnerships(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getActivePartnerships(orgIdHeader, pageable, authToken);
    }

    @PutMapping("/partnerships/{id}/update")
    public ResponseEntity<?> updatePartnership(
            @PathVariable Long id,
            @RequestBody String partnershipDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updatePartnership(id, partnershipDto, orgIdHeader, authToken);
    }

    @PostMapping("/partnerships/{id}/status")
    public ResponseEntity<?> updatePartnershipStatus(
            @PathVariable Long id,
            @RequestBody String statusDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updatePartnershipStatus(id, statusDto, orgIdHeader, authToken);
    }

    // Partnership Agreement with DMS Integration
    @PostMapping("/partnerships/{id}/agreement")
    public ResponseEntity<?> uploadPartnershipAgreement(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "documentName", required = false) String documentName,
            @RequestParam(value = "remarks", required = false) String remarks,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.uploadPartnershipAgreement(
                id, file, documentName, remarks, orgIdHeader, authToken);
    }

    @GetMapping("/partnerships/{id}/agreement")
    public ResponseEntity<?> getPartnershipAgreement(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getPartnershipAgreement(id, orgIdHeader, authToken);
    }

    @DeleteMapping("/partnerships/{id}/agreement")
    public ResponseEntity<?> deletePartnershipAgreement(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deletePartnershipAgreement(id, orgIdHeader, authToken);
    }

    // Partnership Lifecycle Management
    @PostMapping("/partnerships/{id}/transition")
    public ResponseEntity<?> transitionPartnershipStatus(
            @PathVariable Long id,
            @RequestBody String transitionDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionPartnershipStatus(
                id, transitionDto, orgIdHeader, authToken);
    }

    // Partnership Invitation Endpoints
    @PostMapping("/partnership-invitations/create")
    public ResponseEntity<?> createPartnershipInvitation(
            @RequestBody String invitationDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createPartnershipInvitation(invitationDto, orgIdHeader, authToken);
    }

    @PutMapping("/partnership-invitations/{id}/respond")
    public ResponseEntity<?> respondToPartnershipInvitation(
            @PathVariable Long id,
            @RequestBody String responseDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.respondToPartnershipInvitation(
                id, responseDto, orgIdHeader, authToken);
    }

    @GetMapping("/partnership-invitations/{id}")
    public ResponseEntity<?> getPartnershipInvitation(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getPartnershipInvitation(id, orgIdHeader, authToken);
    }

    @GetMapping("/partnership-invitations/sent")
    public ResponseEntity<?> getSentPartnershipInvitations(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSentPartnershipInvitations(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/partnership-invitations/received")
    public ResponseEntity<?> getReceivedPartnershipInvitations(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getReceivedPartnershipInvitations(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/partnership-invitations/pending")
    public ResponseEntity<?> getPendingPartnershipInvitations(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getPendingPartnershipInvitations(orgIdHeader, pageable, authToken);
    }

    @PutMapping("/partnership-invitations/{id}/withdraw")
    public ResponseEntity<?> withdrawPartnershipInvitation(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.withdrawPartnershipInvitation(id, orgIdHeader, authToken);
    }

    // Supplier Discovery Endpoints
    @PostMapping("/suppliers/discover")
    public ResponseEntity<?> discoverSuppliers(
            @RequestBody String filterDto,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.discoverSuppliers(filterDto, orgIdHeader, pageable, authToken);
    }

    @PostMapping("/suppliers/qualify")
    public ResponseEntity<?> qualifySupplier(
            @RequestBody String qualificationDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.qualifySupplier(qualificationDto, orgIdHeader, authToken);
    }

    @GetMapping("/suppliers/qualification/{id}")
    public ResponseEntity<?> getSupplierQualification(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierQualification(id, orgIdHeader, authToken);
    }

    @GetMapping("/suppliers/qualifications")
    public ResponseEntity<?> getAllSupplierQualifications(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllSupplierQualifications(orgIdHeader, pageable, authToken);
    }

    @PutMapping("/suppliers/qualification/{id}/status")
    public ResponseEntity<?> updateSupplierQualificationStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String rejectionReason,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateSupplierQualificationStatus(
                id, status, rejectionReason, orgIdHeader, authToken);
    }

    // Supplier Management Endpoints
    @PostMapping("/suppliers/add")
    public ResponseEntity<?> addSupplier(
            @RequestBody String supplierDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addSupplier(supplierDto, orgIdHeader, authToken);
    }

    @GetMapping("/suppliers/{id}")
    public ResponseEntity<?> getSupplier(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplier(id, orgIdHeader, authToken);
    }

    @GetMapping("/suppliers/all")
    public ResponseEntity<?> getAllSuppliers(
            @RequestParam(required = false) String certification,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minRating,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllSuppliers(
                orgIdHeader, pageable, accountId, category, location, minRating, certification, authToken);
    }

    // Purchase Order Endpoints
    @PostMapping("/purchase-orders/create")
    public ResponseEntity<?> createPurchaseOrder(
            @RequestBody String poDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createPurchaseOrder(poDto, orgIdHeader, authToken);
    }

    @GetMapping("/purchase-orders/{id}")
    public ResponseEntity<?> getPurchaseOrder(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getPurchaseOrder(id, orgIdHeader, authToken);
    }

    @GetMapping("/purchase-orders/all")
    public ResponseEntity<?> getAllPurchaseOrders(
            @RequestParam(required = false) String status,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllPurchaseOrders(orgIdHeader, pageable, status, authToken);
    }

    @PutMapping("/purchase-orders/{id}/update")
    public ResponseEntity<?> updatePurchaseOrder(
            @PathVariable Long id,
            @RequestBody String poDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updatePurchaseOrder(id, poDto, orgIdHeader, authToken);
    }

    @DeleteMapping("/purchase-orders/{id}")
    public ResponseEntity<?> deletePurchaseOrder(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deletePurchaseOrder(id, orgIdHeader, authToken);
    }

    @PutMapping("/purchase-orders/{id}/transition")
    public ResponseEntity<?> transitionPurchaseOrderStatus(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionPurchaseOrderStatus(
                id, newStatus, params, orgIdHeader, authToken);
    }

    @PostMapping("/purchase-orders/{parentPoId}/amend")
    public ResponseEntity<?> createPurchaseOrderAmendment(
            @PathVariable Long parentPoId,
            @RequestBody String amendmentDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createPurchaseOrderAmendment(
                parentPoId, amendmentDto, orgIdHeader, authToken);
    }

    @GetMapping("/purchase-orders/{parentPoId}/amendments")
    public ResponseEntity<?> getPurchaseOrderAmendments(
            @PathVariable Long parentPoId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getPurchaseOrderAmendments(parentPoId, orgIdHeader, authToken);
    }

    // Blanket Order Endpoints (FR-RET-004)
    @PostMapping("/purchase-orders/blanket/{blanketPoId}/process-releases")
    public ResponseEntity<?> processBlanketOrderReleases(
            @PathVariable Long blanketPoId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.processBlanketOrderReleases(blanketPoId, orgIdHeader, authToken);
    }

    @GetMapping("/purchase-orders/blanket/all")
    public ResponseEntity<?> getBlanketOrders(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getBlanketOrders(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/purchase-orders/blanket/{blanketPoId}/releases")
    public ResponseEntity<?> getBlanketOrderReleases(
            @PathVariable Long blanketPoId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getBlanketOrderReleases(blanketPoId, orgIdHeader, authToken);
    }

    // Stock/Inventory Endpoints
    @PostMapping("/stock/add")
    public ResponseEntity<?> addStock(
            @RequestBody String stockDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addStock(stockDto, orgIdHeader, authToken);
    }

    @GetMapping("/stock/{id}")
    public ResponseEntity<?> getStock(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getStock(id, orgIdHeader, authToken);
    }

    @GetMapping("/stock/all")
    public ResponseEntity<?> getAllStocks(
            @RequestParam(required = false) Boolean atOrBelowMinLevel,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) Boolean belowReorderPoint,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllStocks(
                orgIdHeader,
                pageable,
                warehouseId,
                materialId,
                belowReorderPoint,
                atOrBelowMinLevel,
                authToken);
    }

    @GetMapping("/stock/valuation")
    public ResponseEntity<?> getInventoryValuation(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getInventoryValuation(orgIdHeader, authToken);
    }

    @GetMapping("/stock/valuation/warehouse/{warehouseId}")
    public ResponseEntity<?> getWarehouseInventoryValuation(
            @PathVariable Long warehouseId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getWarehouseInventoryValuation(warehouseId, orgIdHeader, authToken);
    }

    @PostMapping("/stock/{stockId}/adjust")
    public ResponseEntity<?> adjustStock(
            @PathVariable Long stockId,
            @RequestParam Double quantity,
            @RequestParam String reason,
            @RequestParam String referenceType,
            @RequestParam Long referenceId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.adjustStock(
                stockId, quantity, reason, referenceType, referenceId, orgIdHeader, authToken);
    }

    @PostMapping("/stock/{stockId}/reserve")
    public ResponseEntity<?> reserveStock(
            @PathVariable Long stockId,
            @RequestParam Double quantity,
            @RequestParam String referenceType,
            @RequestParam Long referenceId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.reserveStock(
                stockId, quantity, referenceType, referenceId, orgIdHeader, authToken);
    }

    @PostMapping("/stock/{stockId}/release-reservation")
    public ResponseEntity<?> releaseReservation(
            @PathVariable Long stockId,
            @RequestParam Double quantity,
            @RequestParam String referenceType,
            @RequestParam Long referenceId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.releaseReservation(
                stockId, quantity, referenceType, referenceId, orgIdHeader, authToken);
    }

    @PostMapping("/stock/transfer")
    public ResponseEntity<?> transferStock(
            @RequestParam Long fromStockId,
            @RequestParam Long toWarehouseId,
            @RequestParam Double quantity,
            @RequestParam String reason,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transferStock(
                fromStockId, toWarehouseId, quantity, reason, orgIdHeader, authToken);
    }

    @PostMapping("/stock/{stockId}/cycle-count")
    public ResponseEntity<?> recordCycleCount(
            @PathVariable Long stockId,
            @RequestParam Double countedQuantity,
            @RequestParam String countedBy,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.recordCycleCount(
                stockId, countedQuantity, countedBy, orgIdHeader, authToken);
    }

    @GetMapping("/stock/reorder-suggestions")
    public ResponseEntity<?> getReorderSuggestions(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getReorderSuggestions(orgIdHeader, authToken);
    }

    @PutMapping("/stock/{stockId}/settings")
    public ResponseEntity<?> updateStockSettings(
            @PathVariable Long stockId,
            @RequestParam Double reorderPoint,
            @RequestParam Double reorderQuantity,
            @RequestParam Double minStockLevel,
            @RequestParam Double maxStockLevel,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateStockSettings(
                stockId,
                reorderPoint,
                reorderQuantity,
                minStockLevel,
                maxStockLevel,
                orgIdHeader,
                authToken);
    }

    // Stock Movement Endpoints
    @PostMapping("/stock-movements/add")
    public ResponseEntity<?> addStockMovement(
            @RequestBody String movementDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addStockMovement(movementDto, orgIdHeader, authToken);
    }

    @GetMapping("/stock-movements/{id}")
    public ResponseEntity<?> getStockMovement(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getStockMovement(id, orgIdHeader, authToken);
    }

    @GetMapping("/stock-movements/all")
    public ResponseEntity<?> getAllStockMovements(
            @RequestParam(required = false) Long materialId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) Long stockId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String referenceType,
            @RequestParam(required = false) Long referenceId,
            @RequestParam(required = false) String batchNumber,
            @RequestParam(required = false) java.sql.Timestamp beforeDate,
            @RequestParam(required = false) java.sql.Timestamp start,
            @RequestParam(required = false) java.sql.Timestamp end,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllStockMovements(
                orgIdHeader,
                pageable,
                stockId,
                warehouseId,
                type,
                referenceType,
                referenceId,
                batchNumber,
                beforeDate,
                start,
                end,
                materialId,
                authToken);
    }

    @GetMapping("/stock-movements/summary")
    public ResponseEntity<?> getMovementSummary(
            @RequestParam java.sql.Timestamp start,
            @RequestParam java.sql.Timestamp end,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getMovementSummary(start, end, orgIdHeader, authToken);
    }

    // Goods Receipt Endpoints
    @PostMapping("/goods-receipts/add")
    public ResponseEntity<?> createGoodsReceipt(
            @RequestBody String grDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createGoodsReceipt(grDto, orgIdHeader, authToken);
    }

    @GetMapping("/goods-receipts/{id}")
    public ResponseEntity<?> getGoodsReceipt(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getGoodsReceipt(id, orgIdHeader, authToken);
    }

    @GetMapping("/goods-receipts/all")
    public ResponseEntity<?> getAllGoodsReceipts(
            @RequestParam(required = false) Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long purchaseOrderId,
            @RequestParam(required = false) Long supplierId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllGoodsReceipts(
                orgIdHeader, pageable, status, purchaseOrderId, supplierId, shipmentId, authToken);
    }

    @GetMapping("/goods-receipts/source/{shipmentId}")
    public ResponseEntity<?> getGoodsReceiptSource(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getGoodsReceiptSource(shipmentId, orgIdHeader, authToken);
    }

    @PutMapping("/goods-receipts/{id}/update")
    public ResponseEntity<?> updateGoodsReceipt(
            @PathVariable Long id,
            @RequestBody String grDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateGoodsReceipt(id, grDto, orgIdHeader, authToken);
    }

    @PutMapping("/goods-receipts/{id}/transition")
    public ResponseEntity<?> transitionGoodsReceiptStatus(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionGoodsReceiptStatus(
                id, newStatus, params, orgIdHeader, authToken);
    }

    // Production Endpoints
    @PostMapping("/production-orders")
    public ResponseEntity<?> createProductionOrder(
            @RequestParam Long productId,
            @RequestParam Double quantity,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String deadline,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createProductionOrder(
                productId, quantity, warehouseId, notes, deadline, orgIdHeader, authToken);
    }

    @GetMapping("/production-orders")
    public ResponseEntity<?> getProductionOrders(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getProductionOrders(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/production-orders/{id}")
    public ResponseEntity<?> getProductionOrder(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getProductionOrder(id, orgIdHeader, authToken);
    }

    @PostMapping("/production-orders/{id}/allocate")
    public ResponseEntity<?> allocateProductionOrder(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.allocateProductionOrder(id, orgIdHeader, authToken);
    }

    @PostMapping("/production-orders/{id}/start")
    public ResponseEntity<?> startProduction(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.startProduction(id, orgIdHeader, authToken);
    }

    @PostMapping("/production-orders/{id}/complete")
    public ResponseEntity<?> completeProduction(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.completeProduction(id, orgIdHeader, authToken);
    }

    @PostMapping("/production-orders/{id}/cancel")
    public ResponseEntity<?> cancelProduction(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.cancelProduction(id, orgIdHeader, authToken);
    }

    @PostMapping("/production-orders/release-batch/{stockId}")
    public ResponseEntity<?> releaseBatch(
            @PathVariable Long stockId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.releaseBatch(stockId, orgIdHeader, authToken);
    }

    // Retailer Consignment/VMI Endpoints
    @GetMapping("/consignment/all")
    public ResponseEntity<?> getRetailerConsignments(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long materialId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerConsignments(
                orgIdHeader, pageable, warehouseId, materialId, authToken);
    }

    @PostMapping("/consignment/{id}/consume")
    public ResponseEntity<?> consumeConsignment(
            @PathVariable Long id,
            @RequestParam Double quantity,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.consumeConsignment(id, quantity, orgIdHeader, authToken);
    }

    @PostMapping("/consignment/{id}/return")
    public ResponseEntity<?> returnConsignment(
            @PathVariable Long id,
            @RequestParam Double quantity,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.returnConsignment(id, quantity, orgIdHeader, authToken);
    }

    @PostMapping("/consignment/{id}/receive")
    public ResponseEntity<?> receiveConsignment(
            @PathVariable Long id,
            @RequestParam Double quantity,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.receiveConsignment(id, quantity, orgIdHeader, authToken);
    }

    @GetMapping("/vmi/all")
    public ResponseEntity<?> getRetailerVmis(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long materialId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerVmis(
                orgIdHeader, pageable, warehouseId, materialId, authToken);
    }

    @PostMapping("/vmi/{id}/receive")
    public ResponseEntity<?> receiveVmi(
            @PathVariable Long id,
            @RequestParam Double quantity,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.receiveVmi(id, quantity, orgIdHeader, authToken);
    }

    // Invoice Endpoints
    @PostMapping("/invoices/add")
    public ResponseEntity<?> createInvoice(
            @RequestBody String invoiceDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createInvoice(invoiceDto, orgIdHeader, authToken);
    }

    @GetMapping("/invoices/{id}")
    public ResponseEntity<?> getInvoice(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getInvoice(id, orgIdHeader, authToken);
    }

    @GetMapping("/invoices/all")
    public ResponseEntity<?> getAllInvoices(
            @RequestParam(required = false) Long supplierId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long purchaseOrderId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllInvoices(
                orgIdHeader, pageable, status, purchaseOrderId, supplierId, authToken);
    }

    @PutMapping("/invoices/{id}/update")
    public ResponseEntity<?> updateInvoice(
            @PathVariable Long id,
            @RequestBody String invoiceDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateInvoice(id, invoiceDto, orgIdHeader, authToken);
    }

    @PutMapping("/invoices/{id}/transition")
    public ResponseEntity<?> transitionInvoiceStatus(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionInvoiceStatus(
                id, newStatus, params, orgIdHeader, authToken);
    }

    @GetMapping("/finance/summary")
    public ResponseEntity<?> getFinanceSummary(
            @RequestParam(required = false) String period,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerFinanceSummary(period, orgIdHeader, authToken);
    }

    @GetMapping("/finance/transactions")
    public ResponseEntity<?> getFinanceTransactions(
            @RequestParam(required = false) String kind,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerFinanceTransactions(
                kind, status, search, from, to, orgIdHeader, pageable, authToken);
    }

    // Three-Way Matching Endpoints
    @GetMapping("/three-way-match/match/{purchaseOrderId}")
    public ResponseEntity<?> performThreeWayMatch(
            @PathVariable Long purchaseOrderId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.performThreeWayMatch(purchaseOrderId, orgIdHeader, authToken);
    }

    @GetMapping("/three-way-match/can-invoice/{purchaseOrderId}")
    public ResponseEntity<?> canInvoice(
            @PathVariable Long purchaseOrderId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.canInvoice(purchaseOrderId, orgIdHeader, authToken);
    }

    @GetMapping("/three-way-match/summary/{purchaseOrderId}")
    public ResponseEntity<?> getMatchingSummary(
            @PathVariable Long purchaseOrderId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getMatchingSummary(purchaseOrderId, orgIdHeader, authToken);
    }

    @PostMapping("/three-way-match/validate-invoice")
    public ResponseEntity<?> validateInvoiceMatch(
            @RequestBody String invoiceDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.validateInvoiceMatch(invoiceDto, orgIdHeader, authToken);
    }

    // Supplier Performance Endpoints
    @PostMapping("/supplier-performance/create")
    public ResponseEntity<?> createSupplierPerformance(
            @RequestBody String performanceDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createSupplierPerformance(performanceDto, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-performance/{id}")
    public ResponseEntity<?> getSupplierPerformance(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierPerformance(id, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-performance/supplier/{supplierId}")
    public ResponseEntity<?> getSupplierPerformanceBySupplier(
            @PathVariable Long supplierId,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierPerformanceBySupplier(
                supplierId, orgIdHeader, pageable, authToken);
    }

    @GetMapping("/supplier-performance/all")
    public ResponseEntity<?> getAllSupplierPerformance(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllSupplierPerformance(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/supplier-performance/period")
    public ResponseEntity<?> getSupplierPerformanceByPeriod(
            @RequestParam java.sql.Date endDate,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam java.sql.Date startDate,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierPerformanceByPeriod(
                orgIdHeader, pageable, startDate, endDate, authToken);
    }

    @GetMapping("/supplier-performance/supplier/{supplierId}/period")
    public ResponseEntity<?> getSupplierPerformanceBySupplierAndPeriod(
            @PathVariable Long supplierId,
            @RequestParam java.sql.Date endDate,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam java.sql.Date startDate,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierPerformanceBySupplierAndPeriod(
                supplierId, orgIdHeader, pageable, startDate, endDate, authToken);
    }

    @GetMapping("/supplier-performance/tier/{tier}")
    public ResponseEntity<?> getSupplierPerformanceByTier(
            @PathVariable String tier,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierPerformanceByTier(orgIdHeader, pageable, tier, authToken);
    }

    @GetMapping("/supplier-performance/supplier/{supplierId}/latest")
    public ResponseEntity<?> getLatestSupplierPerformance(
            @PathVariable Long supplierId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getLatestSupplierPerformance(supplierId, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-performance/summary/account")
    public ResponseEntity<?> getSupplierPerformanceSummaryByAccount(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierPerformanceSummaryByAccount(orgIdHeader, authToken);
    }

    @GetMapping("/supplier-performance/summary/supplier/{supplierId}")
    public ResponseEntity<?> getSupplierPerformanceSummaryBySupplier(
            @PathVariable Long supplierId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierPerformanceSummaryBySupplier(
                supplierId, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-performance/calculate")
    public ResponseEntity<?> calculateSupplierPerformance(
            @RequestParam Long supplierId,
            @RequestParam java.sql.Date startDate,
            @RequestParam java.sql.Date endDate,
            @RequestParam String calculatedBy,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.calculateSupplierPerformance(
                supplierId, orgIdHeader, startDate, endDate, calculatedBy, authToken);
    }

    @PutMapping("/supplier-performance/{id}/update")
    public ResponseEntity<?> updateSupplierPerformance(
            @PathVariable Long id,
            @RequestBody String performanceDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateSupplierPerformance(
                id, performanceDto, orgIdHeader, authToken);
    }

    @DeleteMapping("/supplier-performance/{id}/delete")
    public ResponseEntity<?> deleteSupplierPerformance(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteSupplierPerformance(id, orgIdHeader, authToken);
    }

    // Supplier Risk Monitoring Endpoints (FR-RET-024)
    @PostMapping("/supplier-risk-monitoring/create")
    public ResponseEntity<?> createSupplierRiskMonitoring(
            @RequestBody String riskDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createSupplierRiskMonitoring(riskDto, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/{id}")
    public ResponseEntity<?> getSupplierRiskMonitoring(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierRiskMonitoring(id, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/supplier/{supplierId}")
    public ResponseEntity<?> getSupplierRiskMonitoringBySupplier(
            @PathVariable Long supplierId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierRiskMonitoringBySupplier(
                supplierId, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/partnership/{partnershipId}")
    public ResponseEntity<?> getSupplierRiskMonitoringByPartnership(
            @PathVariable Long partnershipId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierRiskMonitoringByPartnership(
                partnershipId, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/risk-level/{riskLevel}")
    public ResponseEntity<?> getSupplierRiskMonitoringByRiskLevel(
            @PathVariable String riskLevel,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierRiskMonitoringByRiskLevel(
                riskLevel, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/due-for-review")
    public ResponseEntity<?> getSupplierRiskMonitoringDueForReview(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierRiskMonitoringDueForReview(orgIdHeader, authToken);
    }

    @PutMapping("/supplier-risk-monitoring/{id}/update")
    public ResponseEntity<?> updateSupplierRiskMonitoring(
            @PathVariable Long id,
            @RequestBody String riskDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateSupplierRiskMonitoring(id, riskDto, orgIdHeader, authToken);
    }

    @DeleteMapping("/supplier-risk-monitoring/{id}")
    public ResponseEntity<?> deleteSupplierRiskMonitoring(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteSupplierRiskMonitoring(id, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/supplier/{supplierId}/summary")
    public ResponseEntity<?> getSupplierRiskSummary(
            @PathVariable Long supplierId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierRiskSummary(supplierId, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/supplier/{supplierId}/category/{riskCategory}")
    public ResponseEntity<?> getSupplierRiskMonitoringByCategory(
            @PathVariable Long supplierId,
            @PathVariable String riskCategory,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierRiskMonitoringByCategory(
                supplierId, riskCategory, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-risk-monitoring/all")
    public ResponseEntity<?> getAllSupplierRiskMonitoring(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllSupplierRiskMonitoring(orgIdHeader, pageable, authToken);
    }

    // Supplier Contract Endpoints
    @PostMapping("/supplier-contracts/create")
    public ResponseEntity<?> createSupplierContract(
            @RequestBody String contractDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createSupplierContract(contractDto, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-contracts/check")
    public ResponseEntity<?> checkActiveContract(
            @RequestParam Long retailerOrgId,
            @RequestParam String contractType,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.checkActiveContract(
                retailerOrgId, contractType, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-contracts/{id}")
    public ResponseEntity<?> getSupplierContract(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierContract(id, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-contracts/number/{contractNumber}")
    public ResponseEntity<?> getSupplierContractByNumber(
            @PathVariable String contractNumber,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierContractByNumber(contractNumber, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-contracts/all")
    public ResponseEntity<?> getAllSupplierContracts(
            @RequestParam(required = false) java.sql.Date autoRenewalBeforeDate,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String contractType,
            @RequestParam(required = false) java.sql.Date effectiveStartDate,
            @RequestParam(required = false) java.sql.Date effectiveEndDate,
            @RequestParam(required = false) java.sql.Date expiryStartDate,
            @RequestParam(required = false) java.sql.Date expiryEndDate,
            @RequestParam(required = false) Boolean expiringOnly,
            @RequestParam(required = false) java.sql.Date expiringBeforeDate,
            @RequestParam(required = false) Boolean autoRenewalOnly,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllSupplierContracts(
                orgIdHeader,
                pageable,
                status,
                supplierId,
                contractType,
                effectiveStartDate,
                effectiveEndDate,
                expiryStartDate,
                expiryEndDate,
                expiringOnly,
                expiringBeforeDate,
                autoRenewalOnly,
                autoRenewalBeforeDate,
                authToken);
    }

    @GetMapping("/supplier-contracts/expiring")
    public ResponseEntity<?> getExpiringSupplierContracts(
            @RequestParam java.sql.Date beforeDate,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getExpiringSupplierContracts(orgIdHeader, beforeDate, authToken);
    }

    @GetMapping("/supplier-contracts/auto-renewal")
    public ResponseEntity<?> getAutoRenewalSupplierContracts(
            @RequestParam java.sql.Date beforeDate,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAutoRenewalSupplierContracts(orgIdHeader, beforeDate, authToken);
    }

    @GetMapping("/supplier-contracts/supplier/{supplierId}/active")
    public ResponseEntity<?> getActiveSupplierContractBySupplierAndDate(
            @PathVariable Long supplierId,
            @RequestParam java.sql.Date date,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getActiveSupplierContractBySupplierAndDate(
                supplierId, orgIdHeader, date, authToken);
    }

    @GetMapping("/supplier-contracts/summary")
    public ResponseEntity<?> getSupplierContractSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierContractSummary(orgIdHeader, authToken);
    }

    @PutMapping("/supplier-contracts/{id}/update")
    public ResponseEntity<?> updateSupplierContract(
            @PathVariable Long id,
            @RequestBody String contractDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateSupplierContract(id, contractDto, orgIdHeader, authToken);
    }

    @PutMapping("/supplier-contracts/{id}/status")
    public ResponseEntity<?> updateSupplierContractStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String reason,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateSupplierContractStatus(
                id, status, reason, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-contracts/{id}/documents")
    public ResponseEntity<?> uploadSupplierContractDocument(
            @PathVariable Long id,
            @RequestParam MultipartFile file,
            @RequestParam String documentName,
            @RequestParam(required = false) String remarks,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.uploadSupplierContractDocument(
                id, file, documentName, remarks, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-contracts/{id}/documents")
    public ResponseEntity<?> getSupplierContractDocument(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierContractDocument(id, orgIdHeader, authToken);
    }

    @DeleteMapping("/supplier-contracts/{id}/documents")
    public ResponseEntity<?> deleteSupplierContractDocument(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteSupplierContractDocument(id, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-contracts/{id}/document-text")
    public ResponseEntity<?> uploadSupplierContractTextDocument(
            @PathVariable Long id,
            @RequestBody String body,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.uploadSupplierContractTextDocument(id, body, orgIdHeader, authToken);
    }

    @GetMapping("/supplier-contracts/{id}/document-content")
    public ResponseEntity<?> getSupplierContractDocumentContent(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierContractDocumentContent(id, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-contracts/{id}/approve")
    public ResponseEntity<?> approveSupplierContract(
            @PathVariable Long id,
            @RequestParam String approvedBy,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.approveSupplierContract(id, approvedBy, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-contracts/{id}/reject")
    public ResponseEntity<?> rejectSupplierContract(
            @PathVariable Long id,
            @RequestParam String rejectionReason,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.rejectSupplierContract(id, rejectionReason, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-contracts/{id}/terminate")
    public ResponseEntity<?> terminateSupplierContract(
            @PathVariable Long id,
            @RequestParam String reason,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.terminateSupplierContract(id, reason, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-contracts/{id}/suspend")
    public ResponseEntity<?> suspendSupplierContract(
            @PathVariable Long id,
            @RequestParam String reason,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.suspendSupplierContract(id, reason, orgIdHeader, authToken);
    }

    @PostMapping("/supplier-contracts/{id}/renew")
    public ResponseEntity<?> renewSupplierContract(
            @PathVariable Long id,
            @RequestParam java.sql.Date newExpiryDate,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.renewSupplierContract(id, newExpiryDate, orgIdHeader, authToken);
    }

    @DeleteMapping("/supplier-contracts/{id}/delete")
    public ResponseEntity<?> deleteSupplierContract(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteSupplierContract(id, orgIdHeader, authToken);
    }

    // ============================================
    // SHIPMENT ENDPOINTS (Consolidated - FR-RET-030 to FR-RET-034)
    // ============================================

    @PostMapping("/shipments")
    public ResponseEntity<?> createShipment(
            @RequestBody String shipmentDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createShipment(shipmentDto, orgIdHeader, authToken);
    }

    @GetMapping("/shipments/{id}")
    public ResponseEntity<?> getShipment(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getShipment(id, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/{id}/review")
    public ResponseEntity<?> reviewDeliveredShipment(
            @PathVariable Long id,
            @RequestBody(required = false) String review,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.reviewDeliveredShipment(
                id, review == null ? "{}" : review, orgIdHeader, authToken);
    }

    @GetMapping("/shipments/reviewed")
    public ResponseEntity<?> getReviewedShipmentIds(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getReviewedShipmentIds(orgIdHeader, authToken);
    }

    @GetMapping("/shipments/review-summary")
    public ResponseEntity<?> getSupplierReviewSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplierReviewSummary(orgIdHeader, authToken);
    }

    @GetMapping("/shipments/reviews")
    public ResponseEntity<?> getShipmentReviews(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getShipmentReviews(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/shipments")
    public ResponseEntity<?> getAllShipments(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String mode,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) java.sql.Timestamp startDate,
            @RequestParam(required = false) java.sql.Timestamp endDate,
            @RequestParam(required = false) String referenceType,
            @RequestParam(required = false) String search,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllShipments(
                orgIdHeader,
                pageable,
                status,
                mode,
                supplierId,
                warehouseId,
                startDate,
                endDate,
                referenceType,
                search,
                authToken);
    }

    @GetMapping("/core-shipments")
    public ResponseEntity<?> getRetailerCoreShipments(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerCoreShipments(orgIdHeader, pageable, authToken);
    }

    @PutMapping("/shipments/{id}")
    public ResponseEntity<?> updateShipment(
            @PathVariable Long id,
            @RequestBody String shipmentDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateShipment(id, shipmentDto, orgIdHeader, authToken);
    }

    @DeleteMapping("/shipments/{id}")
    public ResponseEntity<?> deleteShipment(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteShipment(id, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/{id}/status")
    public ResponseEntity<?> transitionShipmentStatus(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionShipmentStatus(
                id, newStatus, params, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/{shipmentId}/stops")
    public ResponseEntity<?> addShipmentStop(
            @PathVariable Long shipmentId,
            @RequestBody String stopDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addShipmentStop(shipmentId, stopDto, orgIdHeader, authToken);
    }

    @GetMapping("/shipments/{shipmentId}/stops")
    public ResponseEntity<?> getShipmentStops(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getShipmentStops(shipmentId, orgIdHeader, authToken);
    }

    @PutMapping("/shipments/{shipmentId}/stops/{stopId}")
    public ResponseEntity<?> updateShipmentStop(
            @PathVariable Long shipmentId,
            @PathVariable Long stopId,
            @RequestBody String stopDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateShipmentStop(
                shipmentId, stopId, stopDto, orgIdHeader, authToken);
    }

    @DeleteMapping("/shipments/{shipmentId}/stops/{stopId}")
    public ResponseEntity<?> deleteShipmentStop(
            @PathVariable Long shipmentId,
            @PathVariable Long stopId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteShipmentStop(shipmentId, stopId, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/{shipmentId}/stops/{stopId}/status")
    public ResponseEntity<?> transitionShipmentStopStatus(
            @PathVariable Long shipmentId,
            @PathVariable Long stopId,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionShipmentStopStatus(
                shipmentId, stopId, newStatus, params, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/{shipmentId}/tracking")
    public ResponseEntity<?> addTrackingEvent(
            @PathVariable Long shipmentId,
            @RequestBody String trackingDto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.addTrackingEvent(shipmentId, trackingDto, orgIdHeader, authToken);
    }

    @GetMapping("/shipments/{shipmentId}/tracking")
    public ResponseEntity<?> getTrackingEvents(
            @PathVariable Long shipmentId,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getTrackingEvents(shipmentId, orgIdHeader, pageable, authToken);
    }

    @GetMapping("/shipments/{shipmentId}/tracking/latest")
    public ResponseEntity<?> getLatestTrackingEvent(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getLatestTrackingEvent(shipmentId, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/{shipmentId}/documents")
    public ResponseEntity<?> uploadShipmentDocument(
            @PathVariable Long shipmentId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) String documentName,
            @RequestParam(required = false) String remarks,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.uploadShipmentDocument(
                shipmentId, file, documentType, documentName, remarks, orgIdHeader, authToken);
    }

    @GetMapping("/shipments/{shipmentId}/documents")
    public ResponseEntity<?> getShipmentDocuments(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getShipmentDocuments(shipmentId, orgIdHeader, authToken);
    }

    @DeleteMapping("/shipments/{shipmentId}/documents/{documentId}")
    public ResponseEntity<?> deleteShipmentDocument(
            @PathVariable Long shipmentId,
            @PathVariable Long documentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteShipmentDocument(
                shipmentId, documentId, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/{shipmentId}/freight-cost")
    public ResponseEntity<?> updateFreightCost(
            @PathVariable Long shipmentId,
            @RequestParam Double estimatedCost,
            @RequestParam Double actualCost,
            @RequestParam String currency,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateFreightCost(
                shipmentId, estimatedCost, actualCost, currency, orgIdHeader, authToken);
    }

    @PostMapping("/shipments/search")
    public ResponseEntity<?> searchShipments(
            @RequestBody String searchDto,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.searchShipments(searchDto, orgIdHeader, pageable, authToken);
    }

    @GetMapping("/shipments/attention")
    public ResponseEntity<?> getShipmentsRequiringAttention(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getShipmentsRequiringAttention(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/shipments/overdue")
    public ResponseEntity<?> getOverdueShipments(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getOverdueShipments(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/shipments/date-range")
    public ResponseEntity<?> getShipmentsByDateRange(
            @RequestParam java.sql.Timestamp startDate,
            @RequestParam java.sql.Timestamp endDate,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getShipmentsByDateRange(
                startDate, endDate, orgIdHeader, pageable, authToken);
    }

    // ============================================
    // ABC ANALYSIS (FR-RET-012)
    // ============================================
    @GetMapping("/stocks/abc-analysis")
    public ResponseEntity<?> getAbcAnalysis(
            @RequestParam(required = false) String category,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAbcAnalysis(category, orgIdHeader, authToken);
    }

    // ============================================
    // FREIGHT INVOICE (RET-P07)
    // ============================================
    @PostMapping("/freight-invoices")
    public ResponseEntity<?> createFreightInvoice(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createFreightInvoice(dto, orgIdHeader, authToken);
    }

    @GetMapping("/freight-invoices/{id}")
    public ResponseEntity<?> getFreightInvoice(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getFreightInvoice(id, orgIdHeader, authToken);
    }

    @GetMapping("/freight-invoices")
    public ResponseEntity<?> getAllFreightInvoices(
            @RequestParam(required = false) String pmsStatus,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long shipmentId,
            @RequestParam(required = false) Long logisticsOrgId,
            @RequestParam(required = false) java.sql.Date issuedStart,
            @RequestParam(required = false) java.sql.Date issuedEnd,
            @RequestParam(required = false) java.sql.Date dueStart,
            @RequestParam(required = false) java.sql.Date dueEnd,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllFreightInvoices(
                orgIdHeader,
                pageable,
                status,
                shipmentId,
                logisticsOrgId,
                issuedStart,
                issuedEnd,
                dueStart,
                dueEnd,
                pmsStatus,
                authToken);
    }

    @PutMapping("/freight-invoices/{id}")
    public ResponseEntity<?> updateFreightInvoice(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateFreightInvoice(id, dto, orgIdHeader, authToken);
    }

    @PostMapping("/freight-invoices/{id}/status")
    public ResponseEntity<?> transitionFreightInvoiceStatus(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionFreightInvoiceStatus(
                id, newStatus, params, orgIdHeader, authToken);
    }

    @DeleteMapping("/freight-invoices/{id}")
    public ResponseEntity<?> deleteFreightInvoice(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteFreightInvoice(id, orgIdHeader, authToken);
    }

    @GetMapping("/freight-invoices/summary")
    public ResponseEntity<?> getFreightInvoiceSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getFreightInvoiceSummary(orgIdHeader, authToken);
    }

    @PostMapping("/freight-invoices/{id}/handoff-pms")
    public ResponseEntity<?> handoffFreightInvoiceToPms(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.handoffFreightInvoiceToPms(id, orgIdHeader, authToken);
    }

    @GetMapping("/freight-invoices/{id}/pms-status")
    public ResponseEntity<?> getFreightInvoicePmsStatus(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getFreightInvoicePmsStatus(id, orgIdHeader, authToken);
    }

    @PostMapping("/freight-invoices/{id}/discrepancy")
    public ResponseEntity<?> recordFreightDiscrepancy(
            @PathVariable Long id,
            @RequestParam String reason,
            @RequestParam java.math.BigDecimal amount,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.recordFreightDiscrepancy(id, reason, amount, orgIdHeader, authToken);
    }

    // ============================================
    // DELIVERY APPOINTMENTS (FR-RET-034)
    // ============================================
    @PostMapping("/delivery-appointments")
    public ResponseEntity<?> createDeliveryAppointment(
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.createDeliveryAppointment(dto, orgIdHeader, authToken);
    }

    @GetMapping("/delivery-appointments/{id}")
    public ResponseEntity<?> getDeliveryAppointment(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getDeliveryAppointment(id, orgIdHeader, authToken);
    }

    @GetMapping("/delivery-appointments")
    public ResponseEntity<?> getAllDeliveryAppointments(
            @RequestParam(required = false) java.sql.Timestamp toDate,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long shipmentId,
            @RequestParam(required = false) java.sql.Timestamp fromDate,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllDeliveryAppointments(
                orgIdHeader, pageable, status, warehouseId, shipmentId, fromDate, toDate, authToken);
    }

    @PutMapping("/delivery-appointments/{id}")
    public ResponseEntity<?> updateDeliveryAppointment(
            @PathVariable Long id,
            @RequestBody String dto,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.updateDeliveryAppointment(id, dto, orgIdHeader, authToken);
    }

    @PostMapping("/delivery-appointments/{id}/status")
    public ResponseEntity<?> transitionDeliveryAppointmentStatus(
            @PathVariable Long id,
            @RequestParam String newStatus,
            @RequestBody(required = false) String params,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.transitionDeliveryAppointmentStatus(
                id, newStatus, params, orgIdHeader, authToken);
    }

    @DeleteMapping("/delivery-appointments/{id}")
    public ResponseEntity<?> deleteDeliveryAppointment(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.deleteDeliveryAppointment(id, orgIdHeader, authToken);
    }

    @GetMapping("/delivery-appointments/summary")
    public ResponseEntity<?> getDeliveryAppointmentSummary(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getDeliveryAppointmentSummary(orgIdHeader, authToken);
    }

    // ============================================
    // RETAILER ANALYTICS (RET-P08)
    // ============================================
    @GetMapping("/analytics/dashboard")
    public ResponseEntity<?> getRetailerDashboard(
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerDashboard(orgIdHeader, authToken);
    }

    @GetMapping("/analytics/spend")
    public ResponseEntity<?> getRetailerSpendAnalytics(
            @RequestParam(required = false) String groupBy,
            @RequestParam(required = false) String period,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerSpendAnalytics(groupBy, period, orgIdHeader, authToken);
    }

    @GetMapping("/analytics/visibility/{purchaseOrderId}")
    public ResponseEntity<?> getSupplyChainVisibility(
            @PathVariable Long purchaseOrderId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getSupplyChainVisibility(purchaseOrderId, orgIdHeader, authToken);
    }

    // ============================================
    // ASN / POD / Buyer Quotation passthroughs (Core P1)
    // ============================================
    @GetMapping("/asn/all")
    public ResponseEntity<?> getAllAsns(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAllAsns(orgIdHeader, pageable, authToken);
    }

    @GetMapping("/asn/purchase-order/{poId}")
    public ResponseEntity<?> getAsnByPurchaseOrder(
            @PathVariable Long poId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAsnByPurchaseOrder(poId, orgIdHeader, authToken);
    }

    @GetMapping("/asn/purchase-order-number/{poNumber}")
    public ResponseEntity<?> getAsnByPurchaseOrderNumber(
            @PathVariable String poNumber,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAsnByPurchaseOrderNumber(poNumber, orgIdHeader, authToken);
    }

    @GetMapping("/asn/shipment/{shipmentId}")
    public ResponseEntity<?> getAsnByShipment(
            @PathVariable Long shipmentId,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getAsnByShipment(shipmentId, orgIdHeader, authToken);
    }

    @GetMapping("/shipments/{id}/pod")
    public ResponseEntity<?> getShipmentPod(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getShipmentPod(id, orgIdHeader, authToken);
    }

    @GetMapping("/quotations/all")
    public ResponseEntity<?> getQuotationsByBuyer(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestParam(required = false) String status,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getQuotationsByBuyer(orgIdHeader, status, pageable, authToken);
    }

    @GetMapping("/quotations/{id}")
    public ResponseEntity<?> getQuotationById(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.getRetailerQuotation(id, orgIdHeader, authToken);
    }

    @PutMapping("/quotations/{id}/accept")
    public ResponseEntity<?> acceptQuotation(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.acceptQuotation(id, orgIdHeader, authToken);
    }

    @PutMapping("/quotations/{id}/reject")
    public ResponseEntity<?> rejectQuotation(
            @PathVariable Long id,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String orgIdHeader,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authToken) {
        return coreRetailerService.rejectQuotation(id, orgIdHeader, authToken);
    }
}
