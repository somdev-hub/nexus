package com.nexus.iam.gateway.service.implementations;

import com.nexus.iam.gateway.service.interfaces.CoreLogisticsService;
import com.nexus.iam.properties.CoreWebConstants;
import com.nexus.iam.properties.HrWebConstants;
import com.nexus.iam.utils.CommonConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * Core Logistics Service Implementation (Gateway)
 *
 * <p>Handles logistics-specific Core module operations through IAM gateway. All HTTP calls to Core
 * module are handled here using RestService. IAM driver onboarding is handled separately by
 * {@link com.nexus.iam.service.implementations.DriverOnboardingServiceImpl}.
 */
@Service
@RequiredArgsConstructor
public class CoreLogisticsServiceImpl implements CoreLogisticsService {

    private final RestService restService;

    private final WebConstants webConstants;

    private final CoreWebConstants core;

    private final HrWebConstants hr;

    private final CommonUtils commonUtils;

    // Fleet assets
    @Override
    public ResponseEntity<?> createAsset(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsFleetAssetsCreate(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getAsset(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsFleetAssetsById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllAssets(
            String auth, String org, Pageable p, String status, String assetType, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        core.getCoreLogisticsFleetAssetsAll(), p, "status", status, "assetType", assetType, "search", search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> updateAsset(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsFleetAssetsByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> transitionAssetStatus(
            Long id, String newStatus, Map<String, Object> params, String auth, String org) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreLogisticsFleetAssetsByIdStatusNewStatusByNewStatus(), id, newStatus),
                params,
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> deleteAsset(Long id, String auth, String org) {
        return callDelete(CommonUtils.buildUrl(core.getCoreLogisticsFleetAssetsById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getAssetSummary(String auth, String org) {
        return callGet(core.getCoreLogisticsFleetAssetsSummary(), auth, org);
    }

    @Override
    public ResponseEntity<?> getAssetShipments(
            Long assetId, String auth, String org, Pageable p, String status, String from, String to) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        CommonUtils.buildUrl(core.getCoreLogisticsFleetAssetsByAssetIdShipments(), assetId),
                        p,
                        "status",
                        status,
                        "from",
                        from,
                        "to",
                        to),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> getAssetDrivers(Long assetId, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsFleetAssetsByAssetIdDrivers(), assetId), auth, org);
    }

    @Override
    public ResponseEntity<?> getAssetCurrentShipment(Long assetId, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsFleetAssetsByAssetIdCurrentShipment(), assetId), auth, org);
    }

    // Drivers
    @Override
    public ResponseEntity<?> createDriver(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsFleetDriversCreate(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getDriver(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsFleetDriversById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllDrivers(String auth, String org, Pageable p, String status, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(core.getCoreLogisticsFleetDriversAll(), p, "status", status, "search", search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> updateDriver(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsFleetDriversByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> transitionDriverStatus(
            Long id, String newStatus, Map<String, Object> params, String auth, String org) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreLogisticsFleetDriversByIdStatusNewStatusByNewStatus(), id, newStatus),
                params,
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> deleteDriver(Long id, String auth, String org) {
        return callDelete(CommonUtils.buildUrl(core.getCoreLogisticsFleetDriversById(), id), auth, org);
    }

    // Driver commissions
    @Override
    public ResponseEntity<?> listDriverCommissions(String auth, String org, Pageable p, String status, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(core.getCoreLogisticsFleetDriversCommissions(), p, "status", status, "search", search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> listDriverCommissionItems(Long driverId, String auth, String org, Pageable p, String status) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        CommonUtils.buildUrl(core.getCoreLogisticsFleetDriversByDriverIdCommissions(), driverId),
                        p,
                        "status",
                        status),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> payDriverCommission(
            Long driverId, Long commissionId, Map<String, Object> body, String auth, String org) {
        return callPost(
                CommonUtils.buildUrl(
                        core.getCoreLogisticsFleetDriversByDriverIdCommissionsByCommissionIdPay(), driverId, commissionId),
                body,
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> payDriverCommissions(Long driverId, Map<String, Object> body, String auth, String org) {
        return callPost(CommonUtils.buildUrl(core.getCoreLogisticsFleetDriversByDriverIdCommissionsPayAll(), driverId), body, auth, org);
    }

    // Maintenance
    @Override
    public ResponseEntity<?> createMaintenance(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsFleetMaintenanceCreate(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getMaintenance(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsFleetMaintenanceById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> updateMaintenance(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsFleetMaintenanceByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getAllMaintenance(
            String auth, String org, Pageable p, Long assetId, String status, Boolean isBreakdown, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        core.getCoreLogisticsFleetMaintenanceAll(),
                        p,
                        "assetId",
                        assetId,
                        "status",
                        status,
                        "isBreakdown",
                        isBreakdown,
                        "search",
                        search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> transitionMaintenanceStatus(
            Long id, String newStatus, Map<String, Object> params, String auth, String org) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreLogisticsFleetMaintenanceByIdStatusNewStatusByNewStatus(), id, newStatus),
                params,
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> deleteMaintenance(Long id, String auth, String org) {
        return callDelete(CommonUtils.buildUrl(core.getCoreLogisticsFleetMaintenanceById(), id), auth, org);
    }

    // Load board + quotes
    @Override
    public ResponseEntity<?> getLoadBoard(String auth, String org, Pageable p, String mode, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(core.getCoreLogisticsQuotingLoadBoard(), p, "mode", mode, "search", search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> getPickedUpLoads(String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(core.getCoreLogisticsQuotingPickedUp(), p), auth, org);
    }

    @Override
    public ResponseEntity<?> getDeliveredLoads(String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(core.getCoreLogisticsQuotingDelivered(), p), auth, org);
    }

    @Override
    public ResponseEntity<?> getMyShipmentBoard(String auth, String org, Pageable p, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(core.getCoreLogisticsQuotingMyShipments(), p, "search", search), auth, org);
    }

    @Override
    public ResponseEntity<?> createQuote(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsQuotingQuotesCreate(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getQuote(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsQuotingQuotesById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllQuotes(
            String auth, String org, Pageable p, Long shipmentId, String status, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        core.getCoreLogisticsQuotingQuotesAll(), p, "shipmentId", shipmentId, "status", status, "search", search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> updateQuote(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsQuotingQuotesByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> transitionQuoteStatus(
            Long id, String newStatus, Map<String, Object> params, String auth, String org) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreLogisticsQuotingQuotesByIdStatusNewStatusByNewStatus(), id, newStatus),
                params,
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> deleteQuote(Long id, String auth, String org) {
        return callDelete(CommonUtils.buildUrl(core.getCoreLogisticsQuotingQuotesById(), id), auth, org);
    }

    // Execution
    @Override
    public ResponseEntity<?> assignBooking(Long shipmentId, Map<String, Object> body, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsExecutionShipmentsByShipmentIdAssign(), shipmentId), body, auth, org);
    }

    @Override
    public ResponseEntity<?> transitionShipmentStatus(
            Long shipmentId, String newStatus, Map<String, Object> params, String auth, String org) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreLogisticsExecutionShipmentsByShipmentIdStatusNewStatusByNewStatus(), shipmentId, newStatus),
                params,
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> getShipmentPosition(Long shipmentId, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsExecutionShipmentsByShipmentIdPosition(), shipmentId), auth, org);
    }

    @Override
    public ResponseEntity<?> updateShipmentRoute(Long shipmentId, Map<String, Object> body, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsExecutionShipmentsByShipmentIdRoute(), shipmentId), body, auth, org);
    }

    @Override
    public ResponseEntity<?> getShipmentEta(Long shipmentId, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsExecutionShipmentsByShipmentIdEta(), shipmentId), auth, org);
    }

    @Override
    public ResponseEntity<?> capturePod(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsExecutionPodCapture(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> updatePod(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsExecutionPodByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getPodByShipment(Long shipmentId, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsExecutionPodShipmentByShipmentId(), shipmentId), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllPods(String auth, String org, Pageable p, String search) {
        return callGet(buildPaginatedUrlWithFilters(core.getCoreLogisticsExecutionPodAll(), p, "search", search), auth, org);
    }

    @Override
    public ResponseEntity<?> reportIncident(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsExecutionIncidentsReport(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> updateIncident(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsExecutionIncidentsByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getIncident(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsExecutionIncidentsById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllIncidents(
            String auth, String org, Pageable p, Long shipmentId, String incidentType, String status, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        core.getCoreLogisticsExecutionIncidentsAll(),
                        p,
                        "shipmentId",
                        shipmentId,
                        "incidentType",
                        incidentType,
                        "status",
                        status,
                        "search",
                        search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> transitionIncidentStatus(
            Long id, String newStatus, Map<String, Object> params, String auth, String org) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreLogisticsExecutionIncidentsByIdStatusNewStatusByNewStatus(), id, newStatus),
                params,
                auth,
                org);
    }

    // Operations
    @Override
    public ResponseEntity<?> createGroup(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsOperationsConsolidationCreate(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getGroup(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsOperationsConsolidationById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllGroups(String auth, String org, Pageable p, String status, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(core.getCoreLogisticsOperationsConsolidationAll(), p, "status", status, "search", search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> updateGroup(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsOperationsConsolidationByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> transitionGroupStatus(
            Long id, String newStatus, Map<String, Object> params, String auth, String org) {
        return callPut(
                CommonUtils.buildUrl(core.getCoreLogisticsOperationsConsolidationByIdStatusNewStatusByNewStatus(), id, newStatus),
                params,
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> addShipmentsToGroup(Long id, Map<String, Object> body, String auth, String org) {
        return callPost(CommonUtils.buildUrl(core.getCoreLogisticsOperationsConsolidationByIdShipments(), id), body, auth, org);
    }

    @Override
    public ResponseEntity<?> deleteGroup(Long id, String auth, String org) {
        return callDelete(CommonUtils.buildUrl(core.getCoreLogisticsOperationsConsolidationById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> createCapacity(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsOperationsCapacityCreate(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getCapacity(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsOperationsCapacityById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllCapacities(String auth, String org, Pageable p, String equipmentType, String search) {
        return callGet(
                buildPaginatedUrlWithFilters(core.getCoreLogisticsOperationsCapacityAll(), p, "equipmentType", equipmentType, "search", search),
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> updateCapacity(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsOperationsCapacityByIdUpdate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> deleteCapacity(Long id, String auth, String org) {
        return callDelete(CommonUtils.buildUrl(core.getCoreLogisticsOperationsCapacityById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> extendCapacityForPartnership(Long id, Map<String, Object> dto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCoreLogisticsOperationsCapacityByIdExtendForPartnership(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> createPartnershipQuotation(Map<String, Object> dto, String auth, String org) {
        return callPost(core.getCoreLogisticsPartnershipsQuotations(), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getPartnershipQuotations(String auth, String org, Pageable p, String status) {
        return callGet(buildPaginatedUrlWithFilters(core.getCoreLogisticsPartnershipsQuotations(), p, "status", status), auth, org);
    }

    @Override
    public ResponseEntity<?> getPartnershipQuotation(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCoreLogisticsPartnershipsQuotationsById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getPartnershipRoutes(Long id, String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(CommonUtils.buildUrl(core.getCoreLogisticsPartnershipsByIdRoutes(), id), p), auth, org);
    }

    @Override
    public ResponseEntity<?> activatePartnership(Long id, String auth, String org) {
        return callPost(CommonUtils.buildUrl(core.getCoreLogisticsPartnershipsByIdActivate(), id), null, auth, org);
    }

    @Override
    public ResponseEntity<?> terminatePartnership(Long id, Map<String, Object> dto, String auth, String org) {
        return callPost(CommonUtils.buildUrl(core.getCoreLogisticsPartnershipsByIdTerminate(), id), dto, auth, org);
    }

    @Override
    public ResponseEntity<?> getLogisticsDashboard(String auth, String org) {
        return callGet(core.getCoreLogisticsOperationsAnalyticsDashboard(), auth, org);
    }

    // Partnership Invitations
    @Override
    public ResponseEntity<?> createPartnershipInvitation(Map<String, Object> invitationDto, String auth, String org) {
        return callPost(core.getCorePartnershipInvitationsCreate(), invitationDto, auth, org);
    }

    @Override
    public ResponseEntity<?> respondToPartnershipInvitation(Long id, Map<String, Object> responseDto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCorePartnershipInvitationsByIdRespond(), id), responseDto, auth, org);
    }

    @Override
    public ResponseEntity<?> getPartnershipInvitation(Long id, String auth, String org) {
        return callGet(CommonUtils.buildUrl(core.getCorePartnershipInvitationsById(), id), auth, org);
    }

    @Override
    public ResponseEntity<?> getSentPartnershipInvitations(String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(core.getCorePartnershipInvitationsSent(), p), auth, org);
    }

    @Override
    public ResponseEntity<?> getReceivedPartnershipInvitations(String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(core.getCorePartnershipInvitationsReceived(), p), auth, org);
    }

    @Override
    public ResponseEntity<?> getPendingPartnershipInvitations(String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(core.getCorePartnershipInvitationsPending(), p), auth, org);
    }

    @Override
    public ResponseEntity<?> withdrawPartnershipInvitation(Long id, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCorePartnershipInvitationsByIdWithdraw(), id), null, auth, org);
    }

    // Logistics shipment list
    @Override
    public ResponseEntity<?> getMyShipments(String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(core.getCoreShipmentsByLogisticsOrg(), p), auth, org);
    }

    @Override
    public ResponseEntity<?> getAllPartnerships(String auth, String org, Pageable p) {
        return callGet(buildPaginatedUrl(core.getCorePartnershipsMine(), p), auth, org);
    }

    @Override
    public ResponseEntity<?> updatePartnership(Long id, Map<String, Object> partnershipDto, String auth, String org) {
        return callPut(CommonUtils.buildUrl(core.getCorePartnershipsByIdUpdate(), id), partnershipDto, auth, org);
    }

    @Override
    public ResponseEntity<?> updatePartnershipStatus(Long id, String status, String auth, String org) {
        return callPost(CommonUtils.buildUrl(core.getCorePartnershipsByIdStatus(), id), Map.of("status", status), auth, org);
    }

    // Finance analytics + settlement statements
    @Override
    public ResponseEntity<?> getLogisticsFinanceSummary(String period, String auth, String org) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(core.getCoreFinanceLogisticsSummary());
        if (period != null) {
            builder.queryParam("period", period);
        }
        return callGet(builder.toUriString(), auth, org);
    }

    @Override
    public ResponseEntity<?> getLogisticsFinanceTransactions(
            String kind, String status, String search, String from, String to, String auth, String org, Pageable p) {
        return callGet(
                buildPaginatedUrlWithFilters(
                        core.getCoreFinanceLogisticsTransactions(),
                        p,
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
                auth,
                org);
    }

    @Override
    public ResponseEntity<?> getBillingStatements(Long partnershipId, String auth, String org) {
        String url =
                UriComponentsBuilder.fromUriString(core.getCoreFinanceBillingStatements())
                        .queryParam("partnershipId", partnershipId)
                        .toUriString();
        return callGet(url, auth, org);
    }

    @Override
    public ResponseEntity<?> getBillingOpenTrips(Long partnershipId, String auth, String org) {
        String url =
                UriComponentsBuilder.fromUriString(core.getCoreFinanceBillingOpenTrips())
                        .queryParam("partnershipId", partnershipId)
                        .toUriString();
        return callGet(url, auth, org);
    }

    // ==================== Private helpers ====================

    private ResponseEntity<?> callGet(String url, String authToken, String orgId) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        return restService.iamRestCall(url, null, headers, HttpMethod.GET, null);
    }

    private ResponseEntity<?> callPost(String url, Object body, String authToken, String orgId) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        return restService.iamRestCall(url, body, headers, HttpMethod.POST, null);
    }

    private ResponseEntity<?> callPut(String url, Object body, String authToken, String orgId) {
        Map<String, String> headers = commonUtils.buildJsonHeaders(authToken);
        headers.put(CommonConstants.X_ORGANIZATION_ID, orgId);
        return restService.iamRestCall(url, body, headers, HttpMethod.PUT, null);
    }

    private ResponseEntity<?> callDelete(String url, String authToken, String orgId) {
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

    private String buildPaginatedUrlWithFilters(String baseUrl, Pageable pageable, Object... filters) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl);
        if (pageable != null && !pageable.isUnpaged()) {
            builder.queryParam("page", pageable.getPageNumber()).queryParam("size", pageable.getPageSize());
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
