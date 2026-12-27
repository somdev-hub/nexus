package com.nexus.iam.gateway.service.implementations;

import com.fasterxml.jackson.core.type.TypeReference;
import com.nexus.iam.gateway.service.interfaces.CoreSupplierService;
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
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoreSupplierServiceImpl implements CoreSupplierService {

    private final RestService restService;
    private final WebConstants webConstants;
    private final CoreWebConstants core;
    private final CommonUtils commonUtils;

    // Catalog
    @Override
    public ResponseEntity<?> createCatalog(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierCatalogCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getCatalog(Long id, String orgId, String authToken) {
        return callGet(CommonUtils.buildUrl(core.getCoreSupplierCatalogById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllCatalogs(
            String orgId,
            Pageable pageable,
            String status,
            String category,
            String family,
            String accessLevel,
            Boolean isPublished,
            String search,
            String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierCatalogAll(),
                        pageable,
                        "status",
                        status,
                        "category",
                        category,
                        "family",
                        family,
                        "accessLevel",
                        accessLevel,
                        "isPublished",
                        isPublished,
                        "search",
                        search);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateCatalog(Long id, String dto, String orgId, String authToken) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreSupplierCatalogByIdUpdate(), id), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> transitionCatalogStatus(
            Long id, String newStatus, String params, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierCatalogByIdStatusNewStatusByNewStatus(), id, newStatus);
        return callPut(url, params, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteCatalog(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierCatalogById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getCatalogSummary(String orgId, String authToken) {
        return callGet(core.getCoreSupplierCatalogSummary(), orgId, authToken);
    }

    // Variant
    @Override
    public ResponseEntity<?> createVariant(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierVariantsCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getVariant(Long id, String orgId, String authToken) {
        return callGet(CommonUtils.buildUrl(core.getCoreSupplierVariantsById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllVariants(
            String orgId,
            Pageable pageable,
            Long catalogId,
            String variantType,
            Long bomMaterialId,
            String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierVariantsAll(),
                        pageable,
                        "catalogId",
                        catalogId,
                        "variantType",
                        variantType,
                        "bomMaterialId",
                        bomMaterialId);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateVariant(Long id, String dto, String orgId, String authToken) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreSupplierVariantsByIdUpdate(), id), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteVariant(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierVariantsById(), id), orgId, authToken);
    }

    // Price Tier
    @Override
    public ResponseEntity<?> createPriceTier(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierPriceTiersCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getPriceTier(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierPriceTiersById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllPriceTiers(
            String orgId,
            Pageable pageable,
            Long catalogId,
            String customerSegment,
            Long contractId,
            String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierPriceTiersAll(),
                        pageable,
                        "catalogId",
                        catalogId,
                        "customerSegment",
                        customerSegment,
                        "contractId",
                        contractId);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updatePriceTier(Long id, String dto, String orgId, String authToken) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreSupplierPriceTiersByIdUpdate(), id),
                dto,
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> deletePriceTier(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierPriceTiersById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getPriceForQuantity(
            Long catalogId, Double quantity, String customerSegment, String orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(
                                core.getCoreSupplierPriceTiersAll().replace("/all", "/price-for-quantity"))
                        .queryParam("catalogId", catalogId)
                        .queryParam("quantity", quantity)
                        .queryParamIfPresent("customerSegment", Optional.ofNullable(customerSegment))
                        .toUriString();
        // fallback to direct price-tiers/price-for-quantity endpoint
        url =
                CommonUtils.buildUrl(
                        core
                                .getCoreSupplierPriceTiersPriceForQuantityCatalogIdByCatalogIdQuantityByQuantityById(),
                        catalogId,
                        quantity,
                        (customerSegment != null ? "&customerSegment=" + customerSegment : ""));
        return callGet(url, orgId, authToken);
    }

    // Digital Asset
    @Override
    public ResponseEntity<?> createDigitalAsset(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierDigitalAssetsCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getDigitalAsset(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierDigitalAssetsById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllDigitalAssets(
            String orgId, Pageable pageable, Long catalogId, String assetType, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierDigitalAssetsAll(),
                        pageable,
                        "catalogId",
                        catalogId,
                        "assetType",
                        assetType);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteDigitalAsset(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierDigitalAssetsById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> uploadDigitalAssetFile(
            Long id,
            org.springframework.web.multipart.MultipartFile file,
            String orgId,
            String authToken) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(
                            Map.of(
                                    "error",
                                    "File is required to add a digital asset. Only JPG, PNG and PDF files are allowed."));
        }
        Map<String, String> headers = commonUtils.buildMultipartHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        String url = CommonUtils.buildUrl(core.getCoreSupplierDigitalAssetsByIdFile(), id);
        // Pass the original MultipartFile through so its filename AND content
        // type reach Core/DMS (re-wrapping in a bare Resource would downgrade
        // the part to application/octet-stream and fail DMS type validation).
        org.springframework.util.MultiValueMap<String, Object> body =
                new org.springframework.util.LinkedMultiValueMap<>();
        body.add("file", file);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    // Capacity
    @Override
    public ResponseEntity<?> createCapacity(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierCapacityCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getCapacity(Long id, String orgId, String authToken) {
        return callGet(CommonUtils.buildUrl(core.getCoreSupplierCapacityById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllCapacities(
            String orgId, Pageable pageable, String productLine, String shift, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierCapacityAll(),
                        pageable,
                        "productLine",
                        productLine,
                        "shift",
                        shift);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateCapacity(Long id, String dto, String orgId, String authToken) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreSupplierCapacityByIdUpdate(), id), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteCapacity(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierCapacityById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getCapacitySummary(String orgId, String authToken) {
        return callGet(core.getCoreSupplierCapacitySummary(), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> checkCapacityAvailability(
            Long catalogId,
            Long variantId,
            Double quantity,
            String periodStart,
            String periodEnd,
            String orgId,
            String authToken) {
        StringBuilder url = new StringBuilder(core.getCoreSupplierCapacityAvailability());
        url.append("?catalogId=").append(catalogId);
        if (variantId != null) url.append("&variantId=").append(variantId);
        if (quantity != null) url.append("&quantity=").append(quantity);
        if (periodStart != null) url.append("&periodStart=").append(periodStart);
        if (periodEnd != null) url.append("&periodEnd=").append(periodEnd);
        return callGet(url.toString(), orgId, authToken);
    }

    // ATP
    @Override
    public ResponseEntity<?> getAtpForCatalog(
            Long catalogId, Double quantity, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierAtpCatalogByCatalogIdById(),
                        catalogId,
                        (quantity != null ? "?requestedQuantity=" + quantity : ""));
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAtpForProductLine(
            String productLine, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierAtpProductLineById(),
                        (productLine != null ? "?productLine=" + productLine : ""));
        return callGet(url, orgId, authToken);
    }

    // Orders
    @Override
    public ResponseEntity<?> getSupplierOrder(Long id, String orgId, String authToken) {
        return callGet(CommonUtils.buildUrl(core.getCoreSupplierOrdersById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllSupplierOrders(
            String orgId,
            Pageable pageable,
            String status,
            String poNumber,
            Long buyerOrgId,
            String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierOrdersAll(),
                        pageable,
                        "status",
                        status,
                        "poNumber",
                        poNumber,
                        "buyerOrgId",
                        buyerOrgId);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> acknowledgeOrder(
            Long id, String orgId, String confirmedDeliveryDate, String notes, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreSupplierOrdersByIdAcknowledge(), id);
        if (confirmedDeliveryDate != null || notes != null) {
            UriComponentsBuilder b = UriComponentsBuilder.fromUriString(url);
            if (confirmedDeliveryDate != null)
                b.queryParam("confirmedDeliveryDate", confirmedDeliveryDate);
            if (notes != null) b.queryParam("notes", notes);
            url = b.toUriString();
        }
        return callPut(url, null, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateOrderFulfillment(
            Long id, String updates, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreSupplierOrdersByIdFulfillment(), id);
        return callPut(url, updates, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> createPartialShipment(
            Long purchaseOrderId, String dto, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierOrdersByPurchaseOrderIdPartialShipment(), purchaseOrderId);
        return callPost(url, dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getOrderSummary(String orgId, String authToken) {
        return callGet(core.getCoreSupplierOrdersSummary(), orgId, authToken);
    }

    // Quality
    @Override
    public ResponseEntity<?> createQualityCert(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierQualityCertificatesCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getQualityCert(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierQualityCertificatesById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllQualityCerts(
            String orgId,
            Pageable pageable,
            Long poId,
            Long catalogId,
            String certType,
            String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierQualityCertificatesAll(),
                        pageable,
                        "purchaseOrderId",
                        poId,
                        "catalogId",
                        catalogId,
                        "certificateType",
                        certType);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteQualityCert(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierQualityCertificatesById(), id), orgId, authToken);
    }

    // Quotation
    @Override
    public ResponseEntity<?> createQuotation(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierQuotationsCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getQuotation(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierQuotationsById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllQuotations(
            String orgId,
            Pageable pageable,
            String status,
            Long buyerOrgId,
            String quotationNumber,
            String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierQuotationsAll(),
                        pageable,
                        "status",
                        status,
                        "buyerOrgId",
                        buyerOrgId,
                        "quotationNumber",
                        quotationNumber);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateQuotation(Long id, String dto, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreSupplierQuotationsByIdUpdate(), id);
        return callPut(url, dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> transitionQuotation(
            Long id, String newStatus, String params, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierQuotationsByIdStatusNewStatusByNewStatus(), id, newStatus);
        return callPut(url, params, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> convertQuotation(Long id, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreSupplierQuotationsByIdConvertToOrder(), id);
        return callPost(url, null, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteQuotation(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierQuotationsById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getQuotationSummary(String orgId, String authToken) {
        return callGet(core.getCoreSupplierQuotationsSummary(), orgId, authToken);
    }

    // Forecast
    @Override
    public ResponseEntity<?> createForecast(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierForecastsCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getForecast(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierForecastsById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllForecasts(String orgId, Pageable pageable, String authToken) {
        return callGet(
                buildPaginatedUrl(core.getCoreSupplierForecastsAll(), pageable), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateForecast(Long id, String dto, String orgId, String authToken) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreSupplierForecastsByIdUpdate(), id),
                dto,
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> deleteForecast(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierForecastsById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> transitionForecast(
            Long id, String newStatus, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierForecastsByIdStatusNewStatusByNewStatus(), id, newStatus);
        return callPut(url, null, orgId, authToken);
    }

    // Customer Portal
    @Override
    public ResponseEntity<?> getCustomerOrders(
            Long buyerOrgId, String orgId, Pageable pageable, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierCustomerPortalOrders(), pageable, "buyerOrgId", buyerOrgId);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getCustomerSummary(Long buyerOrgId, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierCustomerPortalSummaryById(),
                        (buyerOrgId != null ? "?buyerOrgId=" + buyerOrgId : ""));
        return callGet(url, orgId, authToken);
    }

    // Account Health
    @Override
    public ResponseEntity<?> getAccountHealth(Long buyerOrgId, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierAccountHealthByBuyerOrgId(), buyerOrgId),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> getAllAccountHealth(String orgId, String authToken) {
        return callGet(core.getCoreSupplierAccountHealthAll(), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAccountHealthSummary(String orgId, String authToken) {
        return callGet(core.getCoreSupplierAccountHealthSummary(), orgId, authToken);
    }

    // Consignment
    @Override
    public ResponseEntity<?> createConsignment(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierConsignmentCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getConsignment(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierConsignmentById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllConsignments(String orgId, Pageable pageable, String authToken) {
        return callGet(
                buildPaginatedUrl(core.getCoreSupplierConsignmentAll(), pageable), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getConsignmentSummary(String orgId, String authToken) {
        return callGet(core.getCoreSupplierConsignmentSummary(), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> adjustConsignment(
            Long id, Double quantity, String reason, String orgId, String authToken) {
        UriComponentsBuilder b =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreSupplierConsignmentByIdAdjust(), id))
                        .queryParam("quantity", quantity);
        if (reason != null) b.queryParam("reason", reason);
        return callPost(b.toUriString(), null, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateConsignment(Long id, String dto, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreSupplierConsignmentByIdUpdate(), id);
        return callPut(url, dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteConsignment(Long id, String orgId, String authToken) {
        return callDelete(
                CommonUtils.buildUrl(core.getCoreSupplierConsignmentById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> fillConsignment(Long id, String body, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreSupplierConsignmentByIdFill(), id);
        return callPost(url, body, orgId, authToken);
    }

    // VMI
    @Override
    public ResponseEntity<?> createVmi(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierVmiCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getVmi(Long id, String orgId, String authToken) {
        return callGet(CommonUtils.buildUrl(core.getCoreSupplierVmiById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllVmi(String orgId, Pageable pageable, String authToken) {
        return callGet(buildPaginatedUrl(core.getCoreSupplierVmiAll(), pageable), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getVmiSuggestions(String orgId, String authToken) {
        return callGet(core.getCoreSupplierVmiReplenishmentSuggestions(), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateVmi(Long id, String dto, String orgId, String authToken) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreSupplierVmiByIdUpdate(), id), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> deleteVmi(Long id, String orgId, String authToken) {
        return callDelete(CommonUtils.buildUrl(core.getCoreSupplierVmiById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> triggerVmiReplenish(Long id, String orgId, String authToken) {
        return callPost(
                CommonUtils.buildUrl(core.getCoreSupplierVmiByIdReplenish(), id), null, orgId, authToken);
    }

    // Analytics
    @Override
    public ResponseEntity<?> getSupplierDashboard(String orgId, String authToken) {
        return callGet(core.getCoreAnalyticsSupplierDashboard(), orgId, authToken);
    }

    // Partnership Invitations (same core URLs as retailer service)
    @Override
    public ResponseEntity<?> createPartnershipInvitation(
            String invitationDto, String orgId, String authToken) {
        return callPost(core.getCorePartnershipInvitationsCreate(), invitationDto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> respondToPartnershipInvitation(
            Long id, String responseDto, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCorePartnershipInvitationsByIdRespond(), id);
        return callPut(url, responseDto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getPartnershipInvitation(Long id, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCorePartnershipInvitationsById(), id);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSentPartnershipInvitations(
            String orgId, Pageable pageable, String authToken) {
        String url = buildPaginatedUrl(core.getCorePartnershipInvitationsSent(), pageable);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getReceivedPartnershipInvitations(
            String orgId, Pageable pageable, String authToken) {
        String url = buildPaginatedUrl(core.getCorePartnershipInvitationsReceived(), pageable);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getPendingPartnershipInvitations(
            String orgId, Pageable pageable, String authToken) {
        String url = buildPaginatedUrl(core.getCorePartnershipInvitationsPending(), pageable);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> withdrawPartnershipInvitation(Long id, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCorePartnershipInvitationsByIdWithdraw(), id);
        return callPut(url, null, orgId, authToken);
    }

    // ASN / POD passthroughs (Core P1)
    @Override
    public ResponseEntity<?> getAsnByPurchaseOrder(Long poId, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreAsnPurchaseOrderByPoId(), poId);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAsnByPurchaseOrderNumber(
            String poNumber, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreAsnPurchaseOrderNumberByPoNumber(), poNumber);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getShipmentPod(Long shipmentId, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreShipmentsByIdPod(), shipmentId);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getAllPartnerships(String orgId, Pageable pageable, String authToken) {
        String url = buildPaginatedUrl(core.getCorePartnershipsMine(), pageable);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updatePartnership(
            Long id, String partnershipDto, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdUpdate(), id);
        return callPut(url, partnershipDto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updatePartnershipStatus(
            Long id, String body, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCorePartnershipsByIdStatus(), id);
        return callPost(url, body, orgId, authToken);
    }

    // Supplier contracts shared with this supplier org (countersign flow).
    // Core serves these at /api/core/supplier-contracts/by-supplier/... .

    @Override
    public ResponseEntity<?> getSupplierContracts(String orgId, Pageable pageable, String authToken) {
        return callGet(
                buildPaginatedUrl(core.getCoreApiSupplierContractsBySupplier(), pageable),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierContract(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreApiSupplierContractsBySupplierById(), id),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> approveSupplierContract(
            Long id, String decidedBy, String orgId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                        CommonUtils.buildUrl(core.getCoreApiSupplierContractsBySupplierByIdApprove(), id));
        if (decidedBy != null && !decidedBy.isBlank()) {
            builder.queryParam("decidedBy", decidedBy);
        }
        return callPost(builder.toUriString(), null, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> rejectSupplierContract(
            Long id, String comments, String decidedBy, String orgId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreApiSupplierContractsBySupplierByIdReject(), id))
                        .queryParam("comments", comments);
        if (decidedBy != null && !decidedBy.isBlank()) {
            builder.queryParam("decidedBy", decidedBy);
        }
        return callPost(builder.toUriString(), null, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> requestSupplierContractAmendments(
            Long id, String comments, String decidedBy, String orgId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(
                                        core.getCoreApiSupplierContractsBySupplierByIdRequestAmendments(), id))
                        .queryParam("comments", comments);
        if (decidedBy != null && !decidedBy.isBlank()) {
            builder.queryParam("decidedBy", decidedBy);
        }
        return callPost(builder.toUriString(), null, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierContractDocumentContent(
            Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreApiSupplierContractsBySupplierByIdDocumentContent(), id),
                orgId,
                authToken);
    }

    // Shared goods receipts (retailer sends GRs for validation/invoicing)
    @Override
    public ResponseEntity<?> getSupplierGoodsReceipts(
            String status, String orgId, Pageable pageable, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierOrdersGoodsReceiptsAll(), pageable, "status", status);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierGoodsReceipt(Long id, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreSupplierOrdersGoodsReceiptsById(), id);
        return callGet(url, orgId, authToken);
    }

    // Supplier-raised invoicing (supplier builds + submits, retailer reviews)

    @Override
    public ResponseEntity<?> createSupplierInvoice(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierInvoicesCreate(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierInvoice(Long id, String orgId, String authToken) {
        return callGet(CommonUtils.buildUrl(core.getCoreSupplierInvoicesById(), id), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierInvoices(
            String status, Long purchaseOrderId, String orgId, Pageable pageable, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierInvoicesAll(),
                        pageable,
                        "status",
                        status,
                        "purchaseOrderId",
                        purchaseOrderId);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateSupplierInvoice(
            Long id, String dto, String orgId, String authToken) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreSupplierInvoicesByIdUpdate(), id), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> transitionSupplierInvoice(
            Long id, String newStatus, String params, String orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreSupplierInvoicesByIdTransition(), id))
                        .queryParam("newStatus", newStatus)
                        .toUriString();
        return callPut(url, params, orgId, authToken);
    }

    // Supplier-owned delivery: logistics marketplace + shipment handover

    @Override
    public ResponseEntity<?> getAvailableLogistics(
            String search, String orgId, Pageable pageable, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierLogisticsMarketplaceAvailable(), pageable, "search", search);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierLogisticsPartnerships(
            String orgId, Pageable pageable, String authToken) {
        return callGet(
                buildPaginatedUrl(core.getCoreSupplierLogisticsMarketplacePartnerships(), pageable),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> createLogisticsProposal(String dto, String orgId, String authToken) {
        return callPost(core.getCoreSupplierLogisticsMarketplaceProposals(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierShipments(
            String status, String orgId, Pageable pageable, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierLogisticsMarketplaceShipments(), pageable, "status", status);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierCoreShipments(
            String orgId, Pageable pageable, String authToken) {
        String url = core.getCoreShipmentsSupplierCore();
        url = buildPaginatedUrl(url, pageable);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> updateCoreShipment(Long id, String dto, String orgId, String authToken) {
        String url = CommonUtils.buildUrl(core.getCoreShipmentsById(), id);
        return callPut(url, dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> transitionCoreShipmentStatus(
            Long id, String newStatus, String params, String orgId, String authToken) {
        UriComponentsBuilder b =
                UriComponentsBuilder.fromUriString(
                                CommonUtils.buildUrl(core.getCoreShipmentsByIdStatus(), id))
                        .queryParam("newStatus", newStatus);
        Map<String, Object> paramsMap =
                restService.parseJsonResponse(params, new TypeReference<Map<String, Object>>() {
                });
        if (paramsMap != null) {
            paramsMap.forEach((k, v) -> b.queryParam(k, v));
        }
        return callPut(b.toUriString(), null, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> handoverShipment(
            Long shipmentId, String dto, String orgId, String authToken) {
        String url =
                CommonUtils.buildUrl(
                        core.getCoreSupplierLogisticsMarketplaceShipmentsByShipmentIdHandover(), shipmentId);
        return callPost(url, dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getLogisticsQuotations(
            String status, String orgId, Pageable pageable, String authToken) {
        String url =
                buildPaginatedUrlWithFilters(
                        core.getCoreSupplierLogisticsMarketplaceQuotations(), pageable, "status", status);
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getLogisticsQuotation(Long id, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreSupplierLogisticsMarketplaceQuotationsById(), id),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> respondToLogisticsQuotation(
            Long id, String dto, String orgId, String authToken) {
        return callPost(
                CommonUtils.buildUrl(core.getCoreSupplierLogisticsMarketplaceQuotationsByIdRespond(), id),
                dto,
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> getMyPrivateRoutes(String orgId, Pageable pageable, String authToken) {
        return callGet(
                buildPaginatedUrl(core.getCoreSupplierLogisticsMarketplaceMyRoutes(), pageable),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> terminateLogisticsPartnership(
            Long id, String dto, String orgId, String authToken) {
        return callPost(
                CommonUtils.buildUrl(
                        core.getCoreSupplierLogisticsMarketplacePartnershipsByIdTerminate(), id),
                dto,
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierShipmentPosition(
            Long shipmentId, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(
                        core.getCoreSupplierLogisticsMarketplaceShipmentsByShipmentIdPosition(), shipmentId),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierShipmentEta(Long shipmentId, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(
                        core.getCoreSupplierLogisticsMarketplaceShipmentsByShipmentIdEta(), shipmentId),
                orgId,
                authToken);
    }

    // Finance analytics + logistics settlement (suite finances pages)

    @Override
    public ResponseEntity<?> getSupplierFinanceSummary(
            String period, String orgId, String authToken) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(core.getCoreFinanceSupplierSummary());
        if (period != null) {
            builder.queryParam("period", period);
        }
        return callGet(builder.toUriString(), orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getSupplierFinanceTransactions(
            String kind,
            String status,
            String search,
            String from,
            String to,
            String orgId,
            Pageable pageable,
            String authToken) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        core.getCoreFinanceSupplierTransactions(),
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
                        to),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> getBillingOpenTrips(Long partnershipId, String orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(core.getCoreFinanceBillingOpenTrips())
                        .queryParam("partnershipId", partnershipId)
                        .toUriString();
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getBillingStatements(
            Long partnershipId, String orgId, String authToken) {
        String url =
                UriComponentsBuilder.fromUriString(core.getCoreFinanceBillingStatements())
                        .queryParam("partnershipId", partnershipId)
                        .toUriString();
        return callGet(url, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> createBillingQuote(String dto, String orgId, String authToken) {
        return callPost(core.getCoreFinanceBillingQuotes(), dto, orgId, authToken);
    }

    @Override
    public ResponseEntity<?> getBillingQuote(String quoteRef, String orgId, String authToken) {
        return callGet(
                CommonUtils.buildUrl(core.getCoreFinanceBillingQuotesByQuoteRef(), quoteRef),
                orgId,
                authToken);
    }

    @Override
    public ResponseEntity<?> markBillingQuotePaid(String dto, String orgId, String authToken) {
        return callPost(core.getCoreFinanceBillingMarkPaid(), dto, orgId, authToken);
    }

    private ResponseEntity<?> callGet(String url, String orgId, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    private ResponseEntity<?> callPost(String url, Object body, String orgId, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    private ResponseEntity<?> callPut(String url, Object body, String orgId, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        return restService.iamRestCall(url, body, headers, HttpMethod.PUT, null);
    }

    private ResponseEntity<?> callDelete(String url, String orgId, String authToken) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        return restService.iamRestCall(url, null, headers, HttpMethod.DELETE, null);
    }

    private String buildPaginatedUrl(String baseUrl, Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) return baseUrl;
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(baseUrl)
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize());
        if (pageable.getSort().isSorted())
            for (Sort.Order o : pageable.getSort())
                builder.queryParam("sort", o.getProperty() + "," + o.getDirection().name());
        return builder.toUriString();
    }

    private String buildPaginatedUrlWithFilters(
            String baseUrl, Pageable pageable, Object... filters) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl);
        if (pageable != null && !pageable.isUnpaged()) {
            builder
                    .queryParam("page", pageable.getPageNumber())
                    .queryParam("size", pageable.getPageSize());
            if (pageable.getSort().isSorted())
                for (Sort.Order o : pageable.getSort())
                    builder.queryParam("sort", o.getProperty() + "," + o.getDirection().name());
        }
        for (int i = 0; i < filters.length; i += 2)
            if (i + 1 < filters.length && filters[i + 1] != null)
                builder.queryParam((String) filters[i], filters[i + 1]);
        return builder.toUriString();
    }
}
