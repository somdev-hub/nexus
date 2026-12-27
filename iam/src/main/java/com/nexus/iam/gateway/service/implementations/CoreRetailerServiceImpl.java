package com.nexus.iam.gateway.service.implementations;

import com.fasterxml.jackson.core.type.TypeReference;
import com.nexus.iam.gateway.service.interfaces.CoreRetailerService;
import com.nexus.iam.properties.CoreWebConstants;
import com.nexus.iam.utils.CommonConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.Optional;

/**
 * Core Retailer Service Implementation
 *
 * <p>Handles retailer-specific Core module operations through IAM gateway. All HTTP calls to Core
 * module are handled here using RestService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CoreRetailerServiceImpl implements CoreRetailerService {

    private final RestService restService;
    private final WebConstants webConstants;
    private final CoreWebConstants core;
    private final CommonUtils commonUtils;

    @Override
    public ResponseEntity<?> addProduct(String productDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreProductsAdd(), productDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getProduct(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllProducts(String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreProductsAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateProduct(
            Long id, String productDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductsById(), id);
        return restService.iamRestCall(url, productDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteProduct(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> browseSupplierCatalog(
            String search,
            String category,
            String family,
            Long supplierOrgId,
            String orgIdHeader,
            Pageable pageable,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        webConstants.getCoreCatalogBrowse(),
                        pageable,
                        "search",
                        search,
                        "category",
                        category,
                        "family",
                        family,
                        "supplierOrgId",
                        supplierOrgId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> addMaterial(String materialDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreMaterialsAdd(), materialDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getMaterial(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreMaterialsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllMaterials(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreMaterialsAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> addWarehouse(String warehouseDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreWarehousesAdd(), warehouseDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getWarehouse(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreWarehousesById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllWarehouses(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreWarehousesAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> addOrder(String orderDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreOrdersAdd(), orderDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getOrder(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreOrdersById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllOrders(String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreOrdersAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> addPartnership(
            String partnershipDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCorePartnershipsAdd(), partnershipDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getPartnership(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllPartnerships(
            String orgIdHeader, Pageable pageable, String authToken) {
        return getAllPartnerships(orgIdHeader, pageable, null, authToken);
    }

    @Override
    public ResponseEntity<?> getAllPartnerships(
            String orgIdHeader, Pageable pageable, String partnershipType, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCorePartnershipsAll(), pageable);
        if (partnershipType != null && !partnershipType.isBlank()) {
            url =
                    url
                            + (url.contains("?") ? "&" : "?")
                            + "partnershipType="
                            + java.net.URLEncoder.encode(
                            partnershipType, java.nio.charset.StandardCharsets.UTF_8);
        }
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getPartnershipsByStatus(
            String status, String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrl(
                        CommonUtils.buildUrl(core.getCorePartnershipsStatusByStatus(), status), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getActivePartnerships(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCorePartnershipsActive(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updatePartnershipStatus(
            Long id, String body, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdStatus(), id);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> updatePartnership(
            Long id, String partnershipDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdUpdate(), id);
        return restService.iamRestCall(url, partnershipDto, headers, HttpMethod.PUT, null);
    }

    // Partnership Agreement with DMS Integration
    @Override
    public ResponseEntity<?> uploadPartnershipAgreement(
            Long id,
            MultipartFile file,
            String documentName,
            String remarks,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildMultipartHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdAgreement(), id);

        org.springframework.util.MultiValueMap<String, Object> body =
                new org.springframework.util.LinkedMultiValueMap<>();
        // Pass the original MultipartFile through so its filename AND content
        // type are preserved (re-wrapping in a bare Resource would downgrade
        // the part to application/octet-stream).
        body.add("file", file);
        if (documentName != null) {
            body.add("documentName", documentName);
        }
        if (remarks != null) {
            body.add("remarks", remarks);
        }

        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getPartnershipAgreement(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdAgreement(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> deletePartnershipAgreement(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdAgreement(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    // Partnership Lifecycle Management
    @Override
    public ResponseEntity<?> transitionPartnershipStatus(
            Long id, String transitionDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdTransition(), id);
        return restService.iamRestCall(url, transitionDto, headers, HttpMethod.POST, null);
    }

    // Partnership Invitation Endpoints
    @Override
    public ResponseEntity<?> createPartnershipInvitation(
            String invitationDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCorePartnershipInvitationsCreate(), invitationDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> respondToPartnershipInvitation(
            Long id, String responseDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipInvitationsByIdRespond(), id);
        return restService.iamRestCall(url, responseDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> getPartnershipInvitation(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipInvitationsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSentPartnershipInvitations(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCorePartnershipInvitationsSent(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getReceivedPartnershipInvitations(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCorePartnershipInvitationsReceived(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getPendingPartnershipInvitations(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCorePartnershipInvitationsPending(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> withdrawPartnershipInvitation(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePartnershipInvitationsByIdWithdraw(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.PUT, null);
    }

    // Supplier Discovery Endpoints
    @Override
    public ResponseEntity<?> discoverSuppliers(
            String filterDto, String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreSuppliersDiscover(), pageable);
        return restService.iamRestCall(url, filterDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> qualifySupplier(
            String qualificationDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreSuppliersQualify(), qualificationDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getSupplierQualification(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSuppliersQualificationById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllSupplierQualifications(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreSuppliersQualifications(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateSupplierQualificationStatus(
            Long id, String status, String rejectionReason, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSuppliersQualificationByIdStatus(), id);
        Map<String, Object> body =
                Map.of(
                        "status", status,
                        "rejectionReason", rejectionReason);
        return restService.iamRestCall(url, body, headers, HttpMethod.PUT, null);
    }

    // Supplier Management Endpoints
    @Override
    public ResponseEntity<?> addSupplier(String supplierDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreSuppliersAdd(), supplierDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getSupplier(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSuppliersById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllSuppliers(
            String orgIdHeader,
            Pageable pageable,
            Long accountId,
            String category,
            String location,
            Double minRating,
            String certification,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSuppliersAll(),
                        pageable,
                        "accountId",
                        accountId,
                        "category",
                        category,
                        "location",
                        location,
                        "minRating",
                        minRating,
                        "certification",
                        certification);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // Purchase Order Endpoints
    @Override
    public ResponseEntity<?> createPurchaseOrder(String poDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCorePurchaseOrdersCreate(), poDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getPurchaseOrder(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePurchaseOrdersById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllPurchaseOrders(
            String orgIdHeader, Pageable pageable, String status, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(core.getCorePurchaseOrdersAll(), pageable, "status", status);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updatePurchaseOrder(
            Long id, String poDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePurchaseOrdersByIdUpdate(), id);
        return restService.iamRestCall(url, poDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deletePurchaseOrder(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePurchaseOrdersById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> transitionPurchaseOrderStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCorePurchaseOrdersByIdTransitionNewStatusByNewStatus(), id, newStatus);
        return restService.iamRestCall(url, params, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> createPurchaseOrderAmendment(
            Long parentPoId, String amendmentDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCorePurchaseOrdersByParentPoIdAmend(), parentPoId);
        return restService.iamRestCall(url, amendmentDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getPurchaseOrderAmendments(
            Long parentPoId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCorePurchaseOrdersByParentPoIdAmendments(), parentPoId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // Blanket Order Endpoints (FR-RET-004)
    @Override
    public ResponseEntity<?> processBlanketOrderReleases(
            Long blanketPoId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCorePurchaseOrdersBlanketByBlanketPoIdProcessReleases(), blanketPoId);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getBlanketOrders(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrlWithFilters(core.getCorePurchaseOrdersBlanketAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getBlanketOrderReleases(
            Long blanketPoId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCorePurchaseOrdersBlanketByBlanketPoIdReleases(), blanketPoId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // Stock/Inventory Endpoints
    @Override
    public ResponseEntity<?> addStock(String stockDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreStocksAdd(), stockDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getStock(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStocksById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllStocks(
            String orgIdHeader,
            Pageable pageable,
            Long warehouseId,
            Long materialId,
            Boolean belowReorderPoint,
            Boolean atOrBelowMinLevel,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreStocksAll(),
                        pageable,
                        "warehouseId",
                        warehouseId,
                        "materialId",
                        materialId,
                        "belowReorderPoint",
                        belowReorderPoint,
                        "atOrBelowMinLevel",
                        atOrBelowMinLevel);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getInventoryValuation(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreStocksValuation(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getWarehouseInventoryValuation(
            Long warehouseId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreStocksValuationWarehouseByWarehouseId(), warehouseId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> adjustStock(
            Long stockId,
            Double quantity,
            String reason,
            String referenceType,
            Long referenceId,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStocksByStockIdAdjust(), stockId);
        Map<String, Object> body =
                Map.of(
                        "quantity", quantity,
                        "reason", reason,
                        "referenceType", referenceType,
                        "referenceId", referenceId);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> reserveStock(
            Long stockId,
            Double quantity,
            String referenceType,
            Long referenceId,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStocksByStockIdReserve(), stockId);
        Map<String, Object> body =
                Map.of(
                        "quantity", quantity,
                        "referenceType", referenceType,
                        "referenceId", referenceId);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> releaseReservation(
            Long stockId,
            Double quantity,
            String referenceType,
            Long referenceId,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStocksByStockIdReleaseReservation(), stockId);
        Map<String, Object> body =
                Map.of(
                        "quantity", quantity,
                        "referenceType", referenceType,
                        "referenceId", referenceId);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> transferStock(
            Long fromStockId,
            Long toWarehouseId,
            Double quantity,
            String reason,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStocksByFromStockIdTransfer(), fromStockId);
        Map<String, Object> body =
                Map.of(
                        "toWarehouseId", toWarehouseId,
                        "quantity", quantity,
                        "reason", reason);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> recordCycleCount(
            Long stockId,
            Double countedQuantity,
            String countedBy,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStocksByStockIdCycleCount(), stockId);
        Map<String, Object> body =
                Map.of(
                        "countedQuantity", countedQuantity,
                        "countedBy", countedBy);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getReorderSuggestions(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreStocksReorderSuggestions(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateStockSettings(
            Long stockId,
            Double reorderPoint,
            Double reorderQuantity,
            Double minStockLevel,
            Double maxStockLevel,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStocksByStockIdSettings(), stockId);
        Map<String, Object> body = new java.util.HashMap<>();
        if (reorderPoint != null) body.put("reorderPoint", reorderPoint);
        if (reorderQuantity != null) body.put("reorderQuantity", reorderQuantity);
        if (minStockLevel != null) body.put("minStockLevel", minStockLevel);
        if (maxStockLevel != null) body.put("maxStockLevel", maxStockLevel);
        return restService.iamRestCall(url, body, headers, HttpMethod.PUT, null);
    }

    // Stock Movement Endpoints
    @Override
    public ResponseEntity<?> addStockMovement(
            String movementDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreStockMovementsAdd(), movementDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getStockMovement(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreStockMovementsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllStockMovements(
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
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreStockMovementsAll(),
                        pageable,
                        "stockId",
                        stockId,
                        "warehouseId",
                        warehouseId,
                        "type",
                        type,
                        "referenceType",
                        referenceType,
                        "referenceId",
                        referenceId,
                        "batchNumber",
                        batchNumber,
                        "beforeDate",
                        beforeDate,
                        "start",
                        start,
                        "end",
                        end,
                        "materialId",
                        materialId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getMovementSummary(
            java.sql.Timestamp start, java.sql.Timestamp end, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreStockMovementsSummaryStartByStartEndByEnd(), start, end);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // Goods Receipt Endpoints
    @Override
    public ResponseEntity<?> createGoodsReceipt(String grDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreGoodsReceiptsCreate(), grDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getGoodsReceipt(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreGoodsReceiptsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllGoodsReceipts(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long purchaseOrderId,
            Long supplierId,
            Long shipmentId,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreGoodsReceiptsAll(),
                        pageable,
                        "status",
                        status,
                        "purchaseOrderId",
                        purchaseOrderId,
                        "supplierId",
                        supplierId,
                        "shipmentId",
                        shipmentId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getGoodsReceiptSource(
            Long shipmentId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreGoodsReceiptsSourceByShipmentId(), shipmentId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateGoodsReceipt(
            Long id, String grDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreGoodsReceiptsByIdUpdate(), id);
        return restService.iamRestCall(url, grDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> transitionGoodsReceiptStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreGoodsReceiptsByIdTransitionNewStatusByNewStatus(), id, newStatus);
        return restService.iamRestCall(url, params, headers, HttpMethod.PUT, null);
    }

    // Production Endpoints
    @Override
    public ResponseEntity<?> createProductionOrder(
            Long productId,
            Double quantity,
            Long warehouseId,
            String notes,
            String deadline,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreProductionOrdersProductIdByProductIdQuantityByQuantityByIdByIdById(),
                        productId,
                        quantity,
                        (warehouseId != null ? "&warehouseId=" + warehouseId : ""),
                        (notes != null
                                ? "&notes="
                                  + java.net.URLEncoder.encode(notes, java.nio.charset.StandardCharsets.UTF_8)
                                : ""),
                        (deadline != null
                                ? "&deadline="
                                  + java.net.URLEncoder.encode(deadline, java.nio.charset.StandardCharsets.UTF_8)
                                : ""));
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getProductionOrders(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreProductionOrders(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getProductionOrder(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductionOrdersById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> allocateProductionOrder(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductionOrdersByIdAllocate(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> startProduction(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductionOrdersByIdStart(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> completeProduction(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductionOrdersByIdComplete(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> cancelProduction(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreProductionOrdersByIdCancel(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> releaseBatch(Long stockId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreProductionOrdersReleaseBatchByStockId(), stockId);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    // Retailer Consignment/VMI Endpoints
    @Override
    public ResponseEntity<?> getRetailerConsignments(
            String orgIdHeader, Pageable pageable, Long warehouseId, Long materialId, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = core.getCoreRetailerConsignmentAll();
        if (warehouseId != null) url += "?warehouseId=" + warehouseId;
        if (materialId != null) url += (url.contains("?") ? "&" : "?") + "materialId=" + materialId;
        url = buildPaginatedUrl(url, pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> consumeConsignment(
            Long id, Double quantity, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreRetailerConsignmentByIdConsumeQuantityByQuantity(), id, quantity);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> returnConsignment(
            Long id, Double quantity, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreRetailerConsignmentByIdReturnQuantityByQuantity(), id, quantity);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> receiveConsignment(
            Long id, Double quantity, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreRetailerConsignmentByIdReceiveQuantityByQuantity(), id, quantity);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getRetailerVmis(
            String orgIdHeader, Pageable pageable, Long warehouseId, Long materialId, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = core.getCoreRetailerVmiAll();
        if (warehouseId != null) url += "?warehouseId=" + warehouseId;
        if (materialId != null) url += (url.contains("?") ? "&" : "?") + "materialId=" + materialId;
        url = buildPaginatedUrl(url, pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> receiveVmi(
            Long id, Double quantity, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreRetailerVmiByIdReceiveQuantityByQuantity(), id, quantity);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> setProductionCapacity(
            Double capacity, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreWarehousesCapacityCapacityByCapacity(), capacity);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    // Invoice Endpoints
    @Override
    public ResponseEntity<?> createInvoice(String invoiceDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreInvoicesCreate(), invoiceDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getInvoice(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreInvoicesById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllInvoices(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long purchaseOrderId,
            Long supplierId,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreInvoicesAll(),
                        pageable,
                        "status",
                        status,
                        "purchaseOrderId",
                        purchaseOrderId,
                        "supplierId",
                        supplierId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateInvoice(
            Long id, String invoiceDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreInvoicesByIdUpdate(), id);
        return restService.iamRestCall(url, invoiceDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> transitionInvoiceStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreInvoicesByIdTransitionNewStatusByNewStatus(), id, newStatus);
        return restService.iamRestCall(url, params, headers, HttpMethod.PUT, null);
    }

    // Three-Way Matching Endpoints
    @Override
    public ResponseEntity<?> performThreeWayMatch(
            Long purchaseOrderId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreThreeWayMatchMatchMatchByPurchaseOrderId(), purchaseOrderId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> canInvoice(Long purchaseOrderId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreThreeWayMatchCanInvoiceCanInvoiceByPurchaseOrderId(), purchaseOrderId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getMatchingSummary(
            Long purchaseOrderId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreThreeWayMatchSummarySummaryByPurchaseOrderId(), purchaseOrderId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> validateInvoiceMatch(
            String invoiceDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreThreeWayMatchValidateInvoice(), invoiceDto, headers, HttpMethod.POST, null);
    }

    // Supplier Performance Endpoints
    @Override
    public ResponseEntity<?> createSupplierPerformance(
            String performanceDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreSupplierPerformanceCreate(), performanceDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getSupplierPerformance(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSupplierPerformanceById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierPerformanceBySupplier(
            Long supplierId, String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrl(
                        CommonUtils.buildUrl(
                                core.getCoreSupplierPerformanceSupplierBySupplierId(), supplierId),
                        pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllSupplierPerformance(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreSupplierPerformanceAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierPerformanceByPeriod(
            String orgIdHeader,
            Pageable pageable,
            java.sql.Date startDate,
            java.sql.Date endDate,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierPerformancePeriod(),
                        pageable,
                        "startDate",
                        startDate,
                        "endDate",
                        endDate);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierPerformanceBySupplierAndPeriod(
            Long supplierId,
            String orgIdHeader,
            Pageable pageable,
            java.sql.Date startDate,
            java.sql.Date endDate,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        CommonUtils.buildUrl(
                                core.getCoreSupplierPerformanceSupplierBySupplierId(), supplierId),
                        pageable,
                        "startDate",
                        startDate,
                        "endDate",
                        endDate);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierPerformanceByTier(
            String orgIdHeader, Pageable pageable, String tier, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrl(
                        CommonUtils.buildUrl(core.getCoreSupplierPerformanceTierByTier(), tier), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // Supplier Risk Monitoring Endpoints (FR-RET-024)
    @Override
    public ResponseEntity<?> createSupplierRiskMonitoring(
            String riskDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreSupplierRiskMonitoringCreate(), riskDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getSupplierRiskMonitoring(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSupplierRiskMonitoringById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierRiskMonitoringBySupplier(
            Long supplierId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreSupplierRiskMonitoringSupplierBySupplierId(), supplierId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierRiskMonitoringByPartnership(
            Long partnershipId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierRiskMonitoringPartnershipByPartnershipId(), partnershipId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierRiskMonitoringByRiskLevel(
            String riskLevel, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreSupplierRiskMonitoringRiskLevelByRiskLevel(), riskLevel);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierRiskMonitoringDueForReview(
            String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreSupplierRiskMonitoringDueForReview(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateSupplierRiskMonitoring(
            Long id, String riskDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSupplierRiskMonitoringByIdUpdate(), id);
        return restService.iamRestCall(url, riskDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteSupplierRiskMonitoring(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSupplierRiskMonitoringById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> getSupplierRiskSummary(
            Long supplierId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierRiskMonitoringSupplierBySupplierIdSummary(), supplierId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierRiskMonitoringByCategory(
            Long supplierId, String riskCategory, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierRiskMonitoringSupplierBySupplierIdCategoryByRiskCategory(),
                        supplierId,
                        riskCategory);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllSupplierRiskMonitoring(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreSupplierRiskMonitoringAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getLatestSupplierPerformance(
            Long supplierId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierPerformanceSupplierBySupplierIdLatest(), supplierId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierPerformanceSummaryByAccount(
            String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreSupplierPerformanceSummaryAccount(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierPerformanceSummaryBySupplier(
            Long supplierId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierPerformanceSummarySupplierBySupplierIdSummary(), supplierId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> calculateSupplierPerformance(
            Long supplierId,
            String orgIdHeader,
            java.sql.Date startDate,
            java.sql.Date endDate,
            String calculatedBy,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierPerformanceCalculate(),
                        null,
                        "supplierId",
                        supplierId,
                        "startDate",
                        startDate,
                        "endDate",
                        endDate,
                        "calculatedBy",
                        calculatedBy);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> updateSupplierPerformance(
            Long id, String performanceDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSupplierPerformanceByIdUpdate(), id);
        return restService.iamRestCall(url, performanceDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteSupplierPerformance(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreSupplierPerformanceByIdDelete(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    // Supplier Contract Endpoints
    @Override
    public ResponseEntity<?> createSupplierContract(
            String contractDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreApiSupplierContracts(), contractDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getSupplierContract(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> checkActiveContract(
            Long retailerOrgId, String contractType, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core
                                .getCoreApiSupplierContractsCheckRetailerOrgIdByRetailerOrgIdContractTypeByContractType(),
                        retailerOrgId,
                        contractType);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierContractByNumber(
            String contractNumber, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreApiSupplierContractsNumberByContractNumber(), contractNumber);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllSupplierContracts(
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
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreApiSupplierContracts(),
                        pageable,
                        "status",
                        status,
                        "supplierId",
                        supplierId,
                        "contractType",
                        contractType,
                        "effectiveStartDate",
                        effectiveStartDate,
                        "effectiveEndDate",
                        effectiveEndDate,
                        "expiryStartDate",
                        expiryStartDate,
                        "expiryEndDate",
                        expiryEndDate,
                        "expiringOnly",
                        expiringOnly,
                        "expiringBeforeDate",
                        expiringBeforeDate,
                        "autoRenewalOnly",
                        autoRenewalOnly,
                        "autoRenewalBeforeDate",
                        autoRenewalBeforeDate);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getExpiringSupplierContracts(
            String orgIdHeader, java.sql.Date beforeDate, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(core.getCoreApiSupplierContractsExpiring())
                        .queryParam("beforeDate", beforeDate)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAutoRenewalSupplierContracts(
            String orgIdHeader, java.sql.Date beforeDate, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(core.getCoreApiSupplierContractsAutoRenewal())
                        .queryParam("beforeDate", beforeDate)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getActiveSupplierContractBySupplierAndDate(
            Long supplierId, String orgIdHeader, java.sql.Date date, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(
                                        core.getCoreApiSupplierContractsActiveBySupplierBySupplierId(), supplierId))
                        .queryParam("date", date)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierContractSummary(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreApiSupplierContractsSummary(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateSupplierContract(
            Long id, String contractDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsById(), id);
        return restService.iamRestCall(url, contractDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> updateSupplierContractStatus(
            Long id, String status, String reason, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdStatus(), id))
                        .queryParam("status", status)
                        .queryParamIfPresent("reason", java.util.Optional.ofNullable(reason))
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> uploadSupplierContractDocument(
            Long id,
            MultipartFile file,
            String documentName,
            String remarks,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildMultipartHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdDocuments(), id);

        org.springframework.util.MultiValueMap<String, Object> body =
                new org.springframework.util.LinkedMultiValueMap<>();
        // Pass the original MultipartFile through so its filename AND content
        // type are preserved (re-wrapping in a bare Resource would downgrade
        // the part to application/octet-stream).
        body.add("file", file);
        if (documentName != null) {
            body.add("documentName", documentName);
        }
        if (remarks != null) {
            body.add("remarks", remarks);
        }

        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getSupplierContractDocument(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdDocuments(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> deleteSupplierContractDocument(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdDocuments(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> uploadSupplierContractTextDocument(
            Long id, String body, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdDocumentText(), id);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getSupplierContractDocumentContent(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdDocumentContent(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> approveSupplierContract(
            Long id, String approvedBy, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdApprove(), id))
                        .queryParam("approvedBy", approvedBy)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> rejectSupplierContract(
            Long id, String rejectionReason, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdReject(), id))
                        .queryParam("rejectionReason", rejectionReason)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> terminateSupplierContract(
            Long id, String reason, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdTerminate(), id))
                        .queryParam("reason", reason)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> suspendSupplierContract(
            Long id, String reason, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdSuspend(), id))
                        .queryParam("reason", reason)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> renewSupplierContract(
            Long id, java.sql.Date newExpiryDate, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreApiSupplierContractsByIdRenew(), id))
                        .queryParam("newExpiryDate", newExpiryDate)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> deleteSupplierContract(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreApiSupplierContractsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    // ============================================
    // SHIPMENT ENDPOINTS (Consolidated - FR-RET-030 to FR-RET-034)
    // ============================================

    @Override
    public ResponseEntity<?> createShipment(
            String shipmentDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreShipmentsCreate(), shipmentDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getShipment(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsRetailerById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAllShipments(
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
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreShipmentsRetailer(),
                        pageable,
                        "status",
                        status,
                        "referenceType",
                        referenceType,
                        "search",
                        search,
                        "mode",
                        mode,
                        "supplierId",
                        supplierId,
                        "warehouseId",
                        warehouseId,
                        "startDate",
                        startDate,
                        "endDate",
                        endDate);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getRetailerCoreShipments(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreShipmentsRetailerCore(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateShipment(
            Long id, String shipmentDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByIdUpdate(), id);
        return restService.iamRestCall(url, shipmentDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteShipment(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> transitionShipmentStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreShipmentsByIdStatus(), id))
                        .queryParam("newStatus", newStatus)
                        .toUriString();
        return restService.iamRestCall(url, params, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> addShipmentStop(
            Long shipmentId, String stopDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdStops(), shipmentId);
        return restService.iamRestCall(url, stopDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getShipmentStops(Long shipmentId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdStops(), shipmentId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateShipmentStop(
            Long shipmentId, Long stopId, String stopDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdStopsByStopId(), shipmentId, stopId);
        return restService.iamRestCall(url, stopDto, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteShipmentStop(
            Long shipmentId, Long stopId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdStopsByStopId(), shipmentId, stopId);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> transitionShipmentStopStatus(
            Long shipmentId,
            Long stopId,
            String newStatus,
            String params,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(
                                        core.getCoreShipmentsByShipmentIdStopsByStopIdStatus(), shipmentId, stopId))
                        .queryParam("newStatus", newStatus)
                        .toUriString();
        return restService.iamRestCall(url, params, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> addTrackingEvent(
            Long shipmentId, String trackingDto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdTracking(), shipmentId);
        return restService.iamRestCall(url, trackingDto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getTrackingEvents(
            Long shipmentId, String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrl(
                        CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdTracking(), shipmentId),
                        pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getLatestTrackingEvent(
            Long shipmentId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdTrackingLatest(), shipmentId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> uploadShipmentDocument(
            Long shipmentId,
            MultipartFile file,
            String documentType,
            String documentName,
            String remarks,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildMultipartHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdDocuments(), shipmentId);

        org.springframework.util.MultiValueMap<String, Object> body =
                new org.springframework.util.LinkedMultiValueMap<>();
        // Pass the original MultipartFile through so its filename AND content
        // type are preserved (re-wrapping in a bare Resource would downgrade
        // the part to application/octet-stream).
        body.add("file", file);
        if (documentType != null) {
            body.add("documentType", documentType);
        }
        if (documentName != null) {
            body.add("documentName", documentName);
        }
        if (remarks != null) {
            body.add("remarks", remarks);
        }

        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getShipmentDocuments(
            Long shipmentId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdDocuments(), shipmentId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> deleteShipmentDocument(
            Long shipmentId, Long documentId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsDocumentsByDocumentId(), documentId);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    @Override
    public ResponseEntity<?> updateFreightCost(
            Long shipmentId,
            Double estimatedCost,
            Double actualCost,
            String currency,
            String orgIdHeader,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdFreightCost(), shipmentId))
                        .queryParam("estimatedCost", estimatedCost)
                        .queryParam("actualCost", actualCost)
                        .queryParam("currency", currency)
                        .toUriString();
        return restService.iamRestCall(url, null, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> searchShipments(
            String searchDto, String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        // Core exposes search as GET /search?q= (not POST with a body).
        Map<String, Object> search =
                restService.parseJsonResponse(searchDto, new TypeReference<Map<String, Object>>() {
                });
        Object rawQ =
                search != null
                        ? (search.get("q") != null
                           ? search.get("q")
                           : search.get("query") != null
                             ? search.get("query")
                             : search.get("searchTerm") != null
                               ? search.get("searchTerm")
                               : search.get("search"))
                        : null;
        String q = rawQ != null ? String.valueOf(rawQ).trim() : "";
        if (q.isEmpty()) {
            String url = buildPaginatedUrl(core.getCoreShipmentsAll(), pageable);
            return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
        }
        String url = buildPaginatedUrlWithFilters(core.getCoreShipmentsSearch(), pageable, "q", q);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getShipmentsRequiringAttention(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreShipmentsAttention(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getOverdueShipments(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreShipmentsOverdue(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> reviewDeliveredShipment(
            Long shipmentId, String review, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByShipmentIdReview(), shipmentId);
        return restService.iamRestCall(url, review, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getReviewedShipmentIds(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = core.getCoreShipmentsReviewed();
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getShipmentReviews(
            String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreShipmentsReviews(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplierReviewSummary(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = core.getCoreShipmentsReviewSummary();
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getShipmentsByDateRange(
            java.sql.Timestamp startDate,
            java.sql.Timestamp endDate,
            String orgIdHeader,
            Pageable pageable,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        // Core parses startDate/endDate via LocalDateTime.parse (ISO-8601),
        // so forward ISO strings rather than Timestamp.toString() output.
        String from = startDate != null ? startDate.toLocalDateTime().toString() : null;
        String to = endDate != null ? endDate.toLocalDateTime().toString() : null;
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreShipmentsDateRange(), pageable, "startDate", from, "endDate", to);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // ============================================
    // ABC Analysis (FR-RET-012)
    // ============================================
    @Override
    public ResponseEntity<?> getAbcAnalysis(String category, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = core.getCoreStocksAbcAnalysis();
        if (category != null && !category.isBlank()) url += "?category=" + category;
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // ============================================
    // Freight Invoice (RET-P07)
    // ============================================
    @Override
    public ResponseEntity<?> createFreightInvoice(String dto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreFreightInvoicesCreate(), dto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getFreightInvoice(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreFreightInvoicesById(), id),
                null,
                headers,
                HttpMethod.GET,
                null);
    }

    @Override
    public ResponseEntity<?> getAllFreightInvoices(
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
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreFreightInvoicesAll(),
                        pageable,
                        "status",
                        status,
                        "shipmentId",
                        shipmentId,
                        "logisticsOrgId",
                        logisticsOrgId,
                        "issuedStart",
                        issuedStart,
                        "issuedEnd",
                        issuedEnd,
                        "dueStart",
                        dueStart,
                        "dueEnd",
                        dueEnd,
                        "pmsStatus",
                        pmsStatus);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateFreightInvoice(
            Long id, String dto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreFreightInvoicesByIdUpdate(), id),
                dto,
                headers,
                HttpMethod.PUT,
                null);
    }

    @Override
    public ResponseEntity<?> transitionFreightInvoiceStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreFreightInvoicesByIdStatusNewStatusByNewStatus(), id, newStatus);
        return restService.iamRestCall(url, params, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteFreightInvoice(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreFreightInvoicesById(), id),
                null,
                headers,
                HttpMethod.DELETE,
                null);
    }

    @Override
    public ResponseEntity<?> getFreightInvoiceSummary(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreFreightInvoicesSummary(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> handoffFreightInvoiceToPms(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreFreightInvoicesByIdHandoffPms(), id),
                null,
                headers,
                HttpMethod.POST,
                null);
    }

    @Override
    public ResponseEntity<?> getFreightInvoicePmsStatus(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreFreightInvoicesByIdPmsStatus(), id),
                null,
                headers,
                HttpMethod.GET,
                null);
    }

    @Override
    public ResponseEntity<?> recordFreightDiscrepancy(
            Long id, String reason, java.math.BigDecimal amount, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreFreightInvoicesByIdDiscrepancyReasonByReasonAmountByAmount(),
                        id,
                        reason,
                        amount);
        return restService.iamRestCall(url, null, headers, HttpMethod.POST, null);
    }

    // ============================================
    // Delivery Appointment (FR-RET-034)
    // ============================================
    @Override
    public ResponseEntity<?> createDeliveryAppointment(
            String dto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreDeliveryAppointmentsCreate(), dto, headers, HttpMethod.POST, null);
    }

    @Override
    public ResponseEntity<?> getDeliveryAppointment(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreDeliveryAppointmentsById(), id),
                null,
                headers,
                HttpMethod.GET,
                null);
    }

    @Override
    public ResponseEntity<?> getAllDeliveryAppointments(
            String orgIdHeader,
            Pageable pageable,
            String status,
            Long warehouseId,
            Long shipmentId,
            java.sql.Timestamp fromDate,
            java.sql.Timestamp toDate,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreDeliveryAppointmentsAll(),
                        pageable,
                        "status",
                        status,
                        "warehouseId",
                        warehouseId,
                        "shipmentId",
                        shipmentId,
                        "fromDate",
                        fromDate,
                        "toDate",
                        toDate);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> updateDeliveryAppointment(
            Long id, String dto, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreDeliveryAppointmentsByIdUpdate(), id),
                dto,
                headers,
                HttpMethod.PUT,
                null);
    }

    @Override
    public ResponseEntity<?> transitionDeliveryAppointmentStatus(
            Long id, String newStatus, String params, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                CommonUtils.buildUrl(
                        core.getCoreDeliveryAppointmentsByIdStatusNewStatusByNewStatus(), id, newStatus);
        return restService.iamRestCall(url, params, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> deleteDeliveryAppointment(
            Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(core.getCoreDeliveryAppointmentsById(), id),
                null,
                headers,
                HttpMethod.DELETE,
                null);
    }

    @Override
    public ResponseEntity<?> getDeliveryAppointmentSummary(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreDeliveryAppointmentsSummary(), null, headers, HttpMethod.GET, null);
    }

    // ============================================
    // Retailer Analytics (RET-P08)
    // ============================================
    @Override
    public ResponseEntity<?> getRetailerDashboard(String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                core.getCoreAnalyticsRetailerDashboard(), null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getRetailerSpendAnalytics(
            String groupBy, String period, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = core.getCoreAnalyticsRetailerSpend();
        if (groupBy != null || period != null) {
            url =
                    UriComponentsBuilder.fromUriString(url)
                            .queryParamIfPresent("groupBy", Optional.ofNullable(groupBy))
                            .queryParamIfPresent("period", Optional.ofNullable(period))
                            .toUriString();
        }
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getSupplyChainVisibility(
            Long purchaseOrderId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        return restService.iamRestCall(
                CommonUtils.buildUrl(
                        core.getCoreAnalyticsRetailerVisibilityByPurchaseOrderId(), purchaseOrderId),
                null,
                headers,
                HttpMethod.GET,
                null);
    }

    // ============================================
    // Finance analytics (suite finances pages)
    // ============================================
    @Override
    public ResponseEntity<?> getRetailerFinanceSummary(
            String period, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = core.getCoreFinanceRetailerSummary();
        if (period != null) {
            url = UriComponentsBuilder.fromUriString(url).queryParam("period", period).toUriString();
        }
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getRetailerFinanceTransactions(
            String kind,
            String status,
            String search,
            String from,
            String to,
            String orgIdHeader,
            Pageable pageable,
            String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreFinanceRetailerTransactions(),
                        pageable,
                        "kind",
                        kind,
                        "status",
                        status,
                        "search",
                        search,
                        "from",
                        from,
                        "to",
                        to);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    // ============================================
    // ASN / POD / Buyer Quotation passthroughs (Core P1)
    // ============================================
    @Override
    public ResponseEntity<?> getAllAsns(String orgIdHeader, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = buildPaginatedUrl(core.getCoreAsnAll(), pageable);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAsnByPurchaseOrder(Long poId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreAsnPurchaseOrderByPoId(), poId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAsnByPurchaseOrderNumber(
            String poNumber, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreAsnPurchaseOrderNumberByPoNumber(), poNumber);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getAsnByShipment(Long shipmentId, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreAsnShipmentByShipmentId(), shipmentId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getShipmentPod(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByIdPod(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getQuotationsByBuyer(
            String orgIdHeader, String status, Pageable pageable, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url =
                buildPaginatedUrlWithFilters(core.getCoreQuotationsByBuyer(), pageable, "status", status);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> getRetailerQuotation(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreQuotationsById(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    @Override
    public ResponseEntity<?> acceptQuotation(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreQuotationsByIdAccept(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.PUT, null);
    }

    @Override
    public ResponseEntity<?> rejectQuotation(Long id, String orgIdHeader, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgIdHeader);
        String url = CommonUtils.buildUrl(core.getCoreQuotationsByIdReject(), id);
        return restService.iamRestCall(url, null, headers, HttpMethod.PUT, null);
    }

    /**
     * Builds a URL with pagination parameters from Pageable Fix: do not send sort=UNSORTED (causes
     * PropertyReferenceException: No property 'UNSORTED' for type 'Product') Also handles null
     * Pageable (e.g., calculateSupplierPerformance passes null)
     */
    private String buildPaginatedUrl(String baseUrl, Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return baseUrl;
        }
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(baseUrl)
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize());
        if (pageable.getSort().isSorted()) {
            for (Sort.Order order : pageable.getSort()) {
                builder.queryParam("sort", order.getProperty() + "," + order.getDirection().name());
            }
        }
        return builder.toUriString();
    }

    /**
     * Builds a URL with pagination and optional filter parameters
     */
    private String buildPaginatedUrlWithFilters(
            String baseUrl, Pageable pageable, Object... filterParams) {
        if (pageable == null || pageable.isUnpaged()) {
            UriComponentsBuilder baseBuilder = UriComponentsBuilder.fromUriString(baseUrl);
            for (int i = 0; i < filterParams.length; i += 2) {
                if (i + 1 < filterParams.length && filterParams[i + 1] != null) {
                    baseBuilder.queryParam((String) filterParams[i], filterParams[i + 1]);
                }
            }
            return baseBuilder.toUriString();
        }
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(baseUrl)
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize());
        if (pageable.getSort().isSorted()) {
            for (Sort.Order order : pageable.getSort()) {
                builder.queryParam("sort", order.getProperty() + "," + order.getDirection().name());
            }
        }

        // filterParams should be key-value pairs: key1, value1, key2, value2, ...
        for (int i = 0; i < filterParams.length; i += 2) {
            if (i + 1 < filterParams.length && filterParams[i + 1] != null) {
                builder.queryParam((String) filterParams[i], filterParams[i + 1]);
            }
        }

        return builder.toUriString();
    }
}
