package com.nexus.iam.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Data
@Component
@PropertySource("classpath:application-urls.properties")
public class CoreWebConstants {

    @Value("${core.analytics.url}")
    private String coreAnalytics;

    @Value("${core.analytics.retailer.url}")
    private String coreAnalyticsRetailer;

    @Value("${core.analytics.retailer.dashboard.url}")
    private String coreAnalyticsRetailerDashboard;

    @Value("${core.analytics.retailer.spend.url}")
    private String coreAnalyticsRetailerSpend;

    @Value("${core.analytics.retailer.visibility.by-purchase-order-id.url}")
    private String coreAnalyticsRetailerVisibilityByPurchaseOrderId;

    @Value("${core.analytics.supplier.dashboard.url}")
    private String coreAnalyticsSupplierDashboard;

    @Value("${core.three-way-match.url}")
    private String coreThreeWayMatch;

    @Value("${core.api.core.supplier-contracts.url}")
    private String coreApiCoreSupplierContracts;

    @Value("${core.three-way-match.match.match.by-purchase-order-id.url}")
    private String coreThreeWayMatchMatchMatchByPurchaseOrderId;

    @Value("${core.three-way-match.can-invoice.can-invoice.by-purchase-order-id.url}")
    private String coreThreeWayMatchCanInvoiceCanInvoiceByPurchaseOrderId;

    @Value("${core.three-way-match.summary.summary.by-purchase-order-id.url}")
    private String coreThreeWayMatchSummarySummaryByPurchaseOrderId;

    @Value("${core.three-way-match.validate-invoice.url}")
    private String coreThreeWayMatchValidateInvoice;

    @Value("${core.api.supplier-contracts.url}")
    private String coreApiSupplierContracts;

    @Value("${core.api.supplier-contracts.by-id.url}")
    private String coreApiSupplierContractsById;

    @Value(
            "${core.api.supplier-contracts.check.retailerOrgId.by-retailer-org-id.contractType.by-contract-type.url}")
    private String
            coreApiSupplierContractsCheckRetailerOrgIdByRetailerOrgIdContractTypeByContractType;

    @Value("${core.api.supplier-contracts.number.by-contract-number.url}")
    private String coreApiSupplierContractsNumberByContractNumber;

    @Value("${core.api.supplier-contracts.expiring.url}")
    private String coreApiSupplierContractsExpiring;

    @Value("${core.api.supplier-contracts.auto-renewal.url}")
    private String coreApiSupplierContractsAutoRenewal;

    @Value("${core.api.supplier-contracts.active-by-supplier.by-supplier-id.url}")
    private String coreApiSupplierContractsActiveBySupplierBySupplierId;

    @Value("${core.api.supplier-contracts.summary.url}")
    private String coreApiSupplierContractsSummary;

    @Value("${core.api.supplier-contracts.by-id.status.url}")
    private String coreApiSupplierContractsByIdStatus;

    @Value("${core.api.supplier-contracts.by-id.documents.url}")
    private String coreApiSupplierContractsByIdDocuments;

    @Value("${core.api.supplier-contracts.by-id.document-text.url}")
    private String coreApiSupplierContractsByIdDocumentText;

    @Value("${core.api.supplier-contracts.by-id.document-content.url}")
    private String coreApiSupplierContractsByIdDocumentContent;

    @Value("${core.api.supplier-contracts.by-id.approve.url}")
    private String coreApiSupplierContractsByIdApprove;

    @Value("${core.api.supplier-contracts.by-id.reject.url}")
    private String coreApiSupplierContractsByIdReject;

    @Value("${core.api.supplier-contracts.by-id.terminate.url}")
    private String coreApiSupplierContractsByIdTerminate;

    @Value("${core.api.supplier-contracts.by-id.suspend.url}")
    private String coreApiSupplierContractsByIdSuspend;

    @Value("${core.api.supplier-contracts.by-id.renew.url}")
    private String coreApiSupplierContractsByIdRenew;

    @Value("${core.api.supplier-contracts.by-supplier.url}")
    private String coreApiSupplierContractsBySupplier;

    @Value("${core.api.supplier-contracts.by-supplier.by-id.url}")
    private String coreApiSupplierContractsBySupplierById;

    @Value("${core.api.supplier-contracts.by-supplier.by-id.approve.url}")
    private String coreApiSupplierContractsBySupplierByIdApprove;

    @Value("${core.api.supplier-contracts.by-supplier.by-id.reject.url}")
    private String coreApiSupplierContractsBySupplierByIdReject;

    @Value("${core.api.supplier-contracts.by-supplier.by-id.request-amendments.url}")
    private String coreApiSupplierContractsBySupplierByIdRequestAmendments;

    @Value("${core.api.supplier-contracts.by-supplier.by-id.document-content.url}")
    private String coreApiSupplierContractsBySupplierByIdDocumentContent;

    @Value("${core.finance.retailer.url}")
    private String coreFinanceRetailer;

    @Value("${core.finance.retailer.summary.url}")
    private String coreFinanceRetailerSummary;

    @Value("${core.finance.retailer.transactions.url}")
    private String coreFinanceRetailerTransactions;

    @Value("${core.finance.url}")
    private String coreFinance;

    @Value("${core.finance.supplier.summary.url}")
    private String coreFinanceSupplierSummary;

    @Value("${core.finance.supplier.transactions.url}")
    private String coreFinanceSupplierTransactions;

    @Value("${core.finance.logistics.summary.url}")
    private String coreFinanceLogisticsSummary;

    @Value("${core.finance.logistics.transactions.url}")
    private String coreFinanceLogisticsTransactions;

    @Value("${core.finance.billing.open-trips.url}")
    private String coreFinanceBillingOpenTrips;

    @Value("${core.finance.billing.statements.url}")
    private String coreFinanceBillingStatements;

    @Value("${core.finance.billing.quotes.url}")
    private String coreFinanceBillingQuotes;

    @Value("${core.finance.billing.quotes.by-quote-ref.url}")
    private String coreFinanceBillingQuotesByQuoteRef;

    @Value("${core.finance.billing.mark-paid.url}")
    private String coreFinanceBillingMarkPaid;

    @Value("${core.goods-receipts.url}")
    private String coreGoodsReceipts;

    @Value("${core.invoices.url}")
    private String coreInvoices;

    @Value("${core.materials.url}")
    private String coreMaterials;

    @Value("${core.products.url}")
    private String coreProducts;

    @Value("${core.stock-movements.url}")
    private String coreStockMovements;

    @Value("${core.stocks.url}")
    private String coreStocks;

    @Value("${core.warehouses.url}")
    private String coreWarehouses;

    @Value("${core.products.add.url}")
    private String coreProductsAdd;

    @Value("${core.products.by-id.url}")
    private String coreProductsById;

    @Value("${core.products.all.url}")
    private String coreProductsAll;

    @Value("${core.materials.add.url}")
    private String coreMaterialsAdd;

    @Value("${core.materials.by-id.url}")
    private String coreMaterialsById;

    @Value("${core.materials.all.url}")
    private String coreMaterialsAll;

    @Value("${core.warehouses.add.url}")
    private String coreWarehousesAdd;

    @Value("${core.warehouses.by-id.url}")
    private String coreWarehousesById;

    @Value("${core.warehouses.all.url}")
    private String coreWarehousesAll;

    @Value("${core.stocks.add.url}")
    private String coreStocksAdd;

    @Value("${core.stocks.by-id.url}")
    private String coreStocksById;

    @Value("${core.stocks.all.url}")
    private String coreStocksAll;

    @Value("${core.stocks.valuation.url}")
    private String coreStocksValuation;

    @Value("${core.stocks.valuation.warehouse.by-warehouse-id.url}")
    private String coreStocksValuationWarehouseByWarehouseId;

    @Value("${core.stocks.by-stock-id.adjust.url}")
    private String coreStocksByStockIdAdjust;

    @Value("${core.stocks.by-stock-id.reserve.url}")
    private String coreStocksByStockIdReserve;

    @Value("${core.stocks.by-stock-id.release-reservation.url}")
    private String coreStocksByStockIdReleaseReservation;

    @Value("${core.stocks.by-from-stock-id.transfer.url}")
    private String coreStocksByFromStockIdTransfer;

    @Value("${core.stocks.by-stock-id.cycle-count.url}")
    private String coreStocksByStockIdCycleCount;

    @Value("${core.stocks.reorder-suggestions.url}")
    private String coreStocksReorderSuggestions;

    @Value("${core.stocks.by-stock-id.settings.url}")
    private String coreStocksByStockIdSettings;

    @Value("${core.stock-movements.add.url}")
    private String coreStockMovementsAdd;

    @Value("${core.stock-movements.by-id.url}")
    private String coreStockMovementsById;

    @Value("${core.stock-movements.all.url}")
    private String coreStockMovementsAll;

    @Value("${core.stock-movements.summary.start.by-start.end.by-end.url}")
    private String coreStockMovementsSummaryStartByStartEndByEnd;

    @Value("${core.goods-receipts.create.url}")
    private String coreGoodsReceiptsCreate;

    @Value("${core.goods-receipts.by-id.url}")
    private String coreGoodsReceiptsById;

    @Value("${core.goods-receipts.all.url}")
    private String coreGoodsReceiptsAll;

    @Value("${core.goods-receipts.source.by-shipment-id.url}")
    private String coreGoodsReceiptsSourceByShipmentId;

    @Value("${core.goods-receipts.by-id.update.url}")
    private String coreGoodsReceiptsByIdUpdate;

    @Value("${core.goods-receipts.by-id.transition.newStatus.by-new-status.url}")
    private String coreGoodsReceiptsByIdTransitionNewStatusByNewStatus;

    @Value("${core.warehouses.capacity.capacity.by-capacity.url}")
    private String coreWarehousesCapacityCapacityByCapacity;

    @Value("${core.invoices.create.url}")
    private String coreInvoicesCreate;

    @Value("${core.invoices.by-id.url}")
    private String coreInvoicesById;

    @Value("${core.invoices.all.url}")
    private String coreInvoicesAll;

    @Value("${core.invoices.by-id.update.url}")
    private String coreInvoicesByIdUpdate;

    @Value("${core.invoices.by-id.transition.newStatus.by-new-status.url}")
    private String coreInvoicesByIdTransitionNewStatusByNewStatus;

    @Value("${core.stocks.abc-analysis.url}")
    private String coreStocksAbcAnalysis;

    @Value("${core.logistics.url}")
    private String coreLogistics;

    @Value("${core.logistics.operations.url}")
    private String coreLogisticsOperations;

    @Value("${core.logistics.quoting.url}")
    private String coreLogisticsQuoting;

    @Value("${core.logistics.execution.incidents.url}")
    private String coreLogisticsExecutionIncidents;

    @Value("${core.logistics.execution.pod.url}")
    private String coreLogisticsExecutionPod;

    @Value("${core.logistics.execution.shipments.url}")
    private String coreLogisticsExecutionShipments;

    @Value("${core.logistics.fleet.assets.url}")
    private String coreLogisticsFleetAssets;

    @Value("${core.logistics.fleet.drivers.url}")
    private String coreLogisticsFleetDrivers;

    @Value("${core.logistics.fleet.maintenance.url}")
    private String coreLogisticsFleetMaintenance;

    @Value("${core.logistics.operations.capacity.url}")
    private String coreLogisticsOperationsCapacity;

    @Value("${core.logistics.operations.consolidation.url}")
    private String coreLogisticsOperationsConsolidation;

    @Value("${core.logistics.quoting.quotes.url}")
    private String coreLogisticsQuotingQuotes;

    @Value("${core.logistics.fleet.assets.create.url}")
    private String coreLogisticsFleetAssetsCreate;

    @Value("${core.logistics.fleet.assets.by-id.url}")
    private String coreLogisticsFleetAssetsById;

    @Value("${core.logistics.fleet.assets.all.url}")
    private String coreLogisticsFleetAssetsAll;

    @Value("${core.logistics.fleet.assets.by-id.update.url}")
    private String coreLogisticsFleetAssetsByIdUpdate;

    @Value("${core.logistics.fleet.assets.by-id.status.newStatus.by-new-status.url}")
    private String coreLogisticsFleetAssetsByIdStatusNewStatusByNewStatus;

    @Value("${core.logistics.fleet.assets.summary.url}")
    private String coreLogisticsFleetAssetsSummary;

    @Value("${core.logistics.fleet.assets.by-asset-id.shipments.url}")
    private String coreLogisticsFleetAssetsByAssetIdShipments;

    @Value("${core.logistics.fleet.assets.by-asset-id.drivers.url}")
    private String coreLogisticsFleetAssetsByAssetIdDrivers;

    @Value("${core.logistics.fleet.assets.by-asset-id.current-shipment.url}")
    private String coreLogisticsFleetAssetsByAssetIdCurrentShipment;

    @Value("${core.logistics.fleet.drivers.create.url}")
    private String coreLogisticsFleetDriversCreate;

    @Value("${core.logistics.fleet.drivers.by-id.url}")
    private String coreLogisticsFleetDriversById;

    @Value("${core.logistics.fleet.drivers.all.url}")
    private String coreLogisticsFleetDriversAll;

    @Value("${core.logistics.fleet.drivers.by-id.update.url}")
    private String coreLogisticsFleetDriversByIdUpdate;

    @Value("${core.logistics.fleet.drivers.by-id.status.newStatus.by-new-status.url}")
    private String coreLogisticsFleetDriversByIdStatusNewStatusByNewStatus;

    @Value("${core.logistics.fleet.drivers.commissions.url}")
    private String coreLogisticsFleetDriversCommissions;

    @Value("${core.logistics.fleet.drivers.by-driver-id.commissions.url}")
    private String coreLogisticsFleetDriversByDriverIdCommissions;

    @Value("${core.logistics.fleet.drivers.by-driver-id.commissions.by-commission-id.pay.url}")
    private String coreLogisticsFleetDriversByDriverIdCommissionsByCommissionIdPay;

    @Value("${core.logistics.fleet.drivers.by-driver-id.commissions.pay-all.url}")
    private String coreLogisticsFleetDriversByDriverIdCommissionsPayAll;

    @Value("${core.logistics.fleet.maintenance.create.url}")
    private String coreLogisticsFleetMaintenanceCreate;

    @Value("${core.logistics.fleet.maintenance.by-id.url}")
    private String coreLogisticsFleetMaintenanceById;

    @Value("${core.logistics.fleet.maintenance.all.url}")
    private String coreLogisticsFleetMaintenanceAll;

    @Value("${core.logistics.fleet.maintenance.by-id.status.newStatus.by-new-status.url}")
    private String coreLogisticsFleetMaintenanceByIdStatusNewStatusByNewStatus;

    @Value("${core.logistics.fleet.maintenance.by-id.update.url}")
    private String coreLogisticsFleetMaintenanceByIdUpdate;

    @Value("${core.logistics.quoting.load-board.url}")
    private String coreLogisticsQuotingLoadBoard;

    @Value("${core.logistics.quoting.picked-up.url}")
    private String coreLogisticsQuotingPickedUp;

    @Value("${core.logistics.quoting.delivered.url}")
    private String coreLogisticsQuotingDelivered;

    @Value("${core.logistics.quoting.my-shipments.url}")
    private String coreLogisticsQuotingMyShipments;

    @Value("${core.logistics.quoting.quotes.create.url}")
    private String coreLogisticsQuotingQuotesCreate;

    @Value("${core.logistics.quoting.quotes.by-id.url}")
    private String coreLogisticsQuotingQuotesById;

    @Value("${core.logistics.quoting.quotes.all.url}")
    private String coreLogisticsQuotingQuotesAll;

    @Value("${core.logistics.quoting.quotes.by-id.update.url}")
    private String coreLogisticsQuotingQuotesByIdUpdate;

    @Value("${core.logistics.quoting.quotes.by-id.status.newStatus.by-new-status.url}")
    private String coreLogisticsQuotingQuotesByIdStatusNewStatusByNewStatus;

    @Value("${core.logistics.execution.shipments.by-shipment-id.assign.url}")
    private String coreLogisticsExecutionShipmentsByShipmentIdAssign;

    @Value("${core.logistics.execution.shipments.by-shipment-id.status.newStatus.by-new-status.url}")
    private String coreLogisticsExecutionShipmentsByShipmentIdStatusNewStatusByNewStatus;

    @Value("${core.logistics.execution.shipments.by-shipment-id.position.url}")
    private String coreLogisticsExecutionShipmentsByShipmentIdPosition;

    @Value("${core.logistics.execution.shipments.by-shipment-id.route.url}")
    private String coreLogisticsExecutionShipmentsByShipmentIdRoute;

    @Value("${core.logistics.execution.shipments.by-shipment-id.eta.url}")
    private String coreLogisticsExecutionShipmentsByShipmentIdEta;

    @Value("${core.logistics.execution.pod.capture.url}")
    private String coreLogisticsExecutionPodCapture;

    @Value("${core.logistics.execution.pod.by-id.update.url}")
    private String coreLogisticsExecutionPodByIdUpdate;

    @Value("${core.logistics.execution.pod.shipment.by-shipment-id.url}")
    private String coreLogisticsExecutionPodShipmentByShipmentId;

    @Value("${core.logistics.execution.pod.all.url}")
    private String coreLogisticsExecutionPodAll;

    @Value("${core.logistics.execution.incidents.report.url}")
    private String coreLogisticsExecutionIncidentsReport;

    @Value("${core.logistics.execution.incidents.by-id.update.url}")
    private String coreLogisticsExecutionIncidentsByIdUpdate;

    @Value("${core.logistics.execution.incidents.by-id.url}")
    private String coreLogisticsExecutionIncidentsById;

    @Value("${core.logistics.execution.incidents.all.url}")
    private String coreLogisticsExecutionIncidentsAll;

    @Value("${core.logistics.execution.incidents.by-id.status.newStatus.by-new-status.url}")
    private String coreLogisticsExecutionIncidentsByIdStatusNewStatusByNewStatus;

    @Value("${core.logistics.operations.consolidation.create.url}")
    private String coreLogisticsOperationsConsolidationCreate;

    @Value("${core.logistics.operations.consolidation.by-id.url}")
    private String coreLogisticsOperationsConsolidationById;

    @Value("${core.logistics.operations.consolidation.all.url}")
    private String coreLogisticsOperationsConsolidationAll;

    @Value("${core.logistics.operations.consolidation.by-id.update.url}")
    private String coreLogisticsOperationsConsolidationByIdUpdate;

    @Value("${core.logistics.operations.consolidation.by-id.status.newStatus.by-new-status.url}")
    private String coreLogisticsOperationsConsolidationByIdStatusNewStatusByNewStatus;

    @Value("${core.logistics.operations.consolidation.by-id.shipments.url}")
    private String coreLogisticsOperationsConsolidationByIdShipments;

    @Value("${core.logistics.operations.capacity.create.url}")
    private String coreLogisticsOperationsCapacityCreate;

    @Value("${core.logistics.operations.capacity.by-id.url}")
    private String coreLogisticsOperationsCapacityById;

    @Value("${core.logistics.operations.capacity.all.url}")
    private String coreLogisticsOperationsCapacityAll;

    @Value("${core.logistics.operations.capacity.by-id.update.url}")
    private String coreLogisticsOperationsCapacityByIdUpdate;

    @Value("${core.logistics.operations.capacity.by-id.extend-for-partnership.url}")
    private String coreLogisticsOperationsCapacityByIdExtendForPartnership;

    @Value("${core.logistics.partnerships.url}")
    private String coreLogisticsPartnerships;

    @Value("${core.logistics.partnerships.quotations.url}")
    private String coreLogisticsPartnershipsQuotations;

    @Value("${core.logistics.partnerships.quotations.by-id.url}")
    private String coreLogisticsPartnershipsQuotationsById;

    @Value("${core.logistics.partnerships.by-id.routes.url}")
    private String coreLogisticsPartnershipsByIdRoutes;

    @Value("${core.logistics.partnerships.by-id.activate.url}")
    private String coreLogisticsPartnershipsByIdActivate;

    @Value("${core.logistics.partnerships.by-id.terminate.url}")
    private String coreLogisticsPartnershipsByIdTerminate;

    @Value("${core.logistics.operations.analytics.dashboard.url}")
    private String coreLogisticsOperationsAnalyticsDashboard;

    @Value("${core.asn.url}")
    private String coreAsn;

    @Value("${core.orders.url}")
    private String coreOrders;

    @Value("${core.purchase-orders.url}")
    private String corePurchaseOrders;

    @Value("${core.quotations.url}")
    private String coreQuotations;

    @Value("${core.purchase-orders.blanket.url}")
    private String corePurchaseOrdersBlanket;

    @Value("${core.orders.add.url}")
    private String coreOrdersAdd;

    @Value("${core.orders.by-id.url}")
    private String coreOrdersById;

    @Value("${core.orders.all.url}")
    private String coreOrdersAll;

    @Value("${core.purchase-orders.create.url}")
    private String corePurchaseOrdersCreate;

    @Value("${core.purchase-orders.by-id.url}")
    private String corePurchaseOrdersById;

    @Value("${core.purchase-orders.all.url}")
    private String corePurchaseOrdersAll;

    @Value("${core.purchase-orders.by-id.update.url}")
    private String corePurchaseOrdersByIdUpdate;

    @Value("${core.purchase-orders.by-id.transition.newStatus.by-new-status.url}")
    private String corePurchaseOrdersByIdTransitionNewStatusByNewStatus;

    @Value("${core.purchase-orders.by-parent-po-id.amend.url}")
    private String corePurchaseOrdersByParentPoIdAmend;

    @Value("${core.purchase-orders.by-parent-po-id.amendments.url}")
    private String corePurchaseOrdersByParentPoIdAmendments;

    @Value("${core.purchase-orders.blanket.by-blanket-po-id.process-releases.url}")
    private String corePurchaseOrdersBlanketByBlanketPoIdProcessReleases;

    @Value("${core.purchase-orders.blanket.all.url}")
    private String corePurchaseOrdersBlanketAll;

    @Value("${core.purchase-orders.blanket.by-blanket-po-id.releases.url}")
    private String corePurchaseOrdersBlanketByBlanketPoIdReleases;

    @Value("${core.asn.all.url}")
    private String coreAsnAll;

    @Value("${core.asn.purchase-order.by-po-id.url}")
    private String coreAsnPurchaseOrderByPoId;

    @Value("${core.asn.purchase-order-number.by-po-number.url}")
    private String coreAsnPurchaseOrderNumberByPoNumber;

    @Value("${core.asn.shipment.by-shipment-id.url}")
    private String coreAsnShipmentByShipmentId;

    @Value("${core.quotations.by-buyer.url}")
    private String coreQuotationsByBuyer;

    @Value("${core.quotations.by-id.url}")
    private String coreQuotationsById;

    @Value("${core.quotations.by-id.accept.url}")
    private String coreQuotationsByIdAccept;

    @Value("${core.quotations.by-id.reject.url}")
    private String coreQuotationsByIdReject;

    @Value("${core.partnership-invitations.url}")
    private String corePartnershipInvitations;

    @Value("${core.partnerships.url}")
    private String corePartnerships;

    @Value("${core.supplier-performance.url}")
    private String coreSupplierPerformance;

    @Value("${core.supplier-risk-monitoring.url}")
    private String coreSupplierRiskMonitoring;

    @Value("${core.supplier-performance.summary.url}")
    private String coreSupplierPerformanceSummary;

    @Value("${core.supplier-performance.supplier.url}")
    private String coreSupplierPerformanceSupplier;

    @Value("${core.supplier-risk-monitoring.supplier.url}")
    private String coreSupplierRiskMonitoringSupplier;

    @Value("${core.partnerships.add.url}")
    private String corePartnershipsAdd;

    @Value("${core.partnerships.by-id.url}")
    private String corePartnershipsById;

    @Value("${core.partnerships.all.url}")
    private String corePartnershipsAll;

    @Value("${core.partnerships.status.by-status.url}")
    private String corePartnershipsStatusByStatus;

    @Value("${core.partnerships.active.url}")
    private String corePartnershipsActive;

    @Value("${core.partnerships.by-id.status.url}")
    private String corePartnershipsByIdStatus;

    @Value("${core.partnerships.by-id.update.url}")
    private String corePartnershipsByIdUpdate;

    @Value("${core.partnerships.by-id.agreement.url}")
    private String corePartnershipsByIdAgreement;

    @Value("${core.partnerships.by-id.transition.url}")
    private String corePartnershipsByIdTransition;

    @Value("${core.partnership-invitations.create.url}")
    private String corePartnershipInvitationsCreate;

    @Value("${core.partnership-invitations.by-id.respond.url}")
    private String corePartnershipInvitationsByIdRespond;

    @Value("${core.partnership-invitations.by-id.url}")
    private String corePartnershipInvitationsById;

    @Value("${core.partnership-invitations.sent.url}")
    private String corePartnershipInvitationsSent;

    @Value("${core.partnership-invitations.received.url}")
    private String corePartnershipInvitationsReceived;

    @Value("${core.partnership-invitations.pending.url}")
    private String corePartnershipInvitationsPending;

    @Value("${core.partnership-invitations.by-id.withdraw.url}")
    private String corePartnershipInvitationsByIdWithdraw;

    @Value("${core.supplier-performance.create.url}")
    private String coreSupplierPerformanceCreate;

    @Value("${core.supplier-performance.by-id.url}")
    private String coreSupplierPerformanceById;

    @Value("${core.supplier-performance.supplier.by-supplier-id.url}")
    private String coreSupplierPerformanceSupplierBySupplierId;

    @Value("${core.supplier-performance.all.url}")
    private String coreSupplierPerformanceAll;

    @Value("${core.supplier-performance.period.url}")
    private String coreSupplierPerformancePeriod;

    @Value("${core.supplier-performance.tier.by-tier.url}")
    private String coreSupplierPerformanceTierByTier;

    @Value("${core.supplier-risk-monitoring.create.url}")
    private String coreSupplierRiskMonitoringCreate;

    @Value("${core.supplier-risk-monitoring.by-id.url}")
    private String coreSupplierRiskMonitoringById;

    @Value("${core.supplier-risk-monitoring.supplier.by-supplier-id.url}")
    private String coreSupplierRiskMonitoringSupplierBySupplierId;

    @Value("${core.supplier-risk-monitoring.partnership.by-partnership-id.url}")
    private String coreSupplierRiskMonitoringPartnershipByPartnershipId;

    @Value("${core.supplier-risk-monitoring.risk-level.by-risk-level.url}")
    private String coreSupplierRiskMonitoringRiskLevelByRiskLevel;

    @Value("${core.supplier-risk-monitoring.due-for-review.url}")
    private String coreSupplierRiskMonitoringDueForReview;

    @Value("${core.supplier-risk-monitoring.by-id.update.url}")
    private String coreSupplierRiskMonitoringByIdUpdate;

    @Value("${core.supplier-risk-monitoring.supplier.by-supplier-id.summary.url}")
    private String coreSupplierRiskMonitoringSupplierBySupplierIdSummary;

    @Value("${core.supplier-risk-monitoring.supplier.by-supplier-id.category.by-risk-category.url}")
    private String coreSupplierRiskMonitoringSupplierBySupplierIdCategoryByRiskCategory;

    @Value("${core.supplier-risk-monitoring.all.url}")
    private String coreSupplierRiskMonitoringAll;

    @Value("${core.supplier-performance.supplier.by-supplier-id.latest.url}")
    private String coreSupplierPerformanceSupplierBySupplierIdLatest;

    @Value("${core.supplier-performance.summary.account.url}")
    private String coreSupplierPerformanceSummaryAccount;

    @Value("${core.supplier-performance.summary.supplier.by-supplier-id.summary.url}")
    private String coreSupplierPerformanceSummarySupplierBySupplierIdSummary;

    @Value("${core.supplier-performance.calculate.url}")
    private String coreSupplierPerformanceCalculate;

    @Value("${core.supplier-performance.by-id.update.url}")
    private String coreSupplierPerformanceByIdUpdate;

    @Value("${core.supplier-performance.by-id.delete.url}")
    private String coreSupplierPerformanceByIdDelete;

    @Value("${core.partnerships.mine.url}")
    private String corePartnershipsMine;

    @Value("${core.production-orders.url}")
    private String coreProductionOrders;

    @Value(
            "${core.production-orders.productId.by-product-id.quantity.by-quantity.by-id.by-id.by-id.url}")
    private String coreProductionOrdersProductIdByProductIdQuantityByQuantityByIdByIdById;

    @Value("${core.production-orders.by-id.url}")
    private String coreProductionOrdersById;

    @Value("${core.production-orders.by-id.allocate.url}")
    private String coreProductionOrdersByIdAllocate;

    @Value("${core.production-orders.by-id.start.url}")
    private String coreProductionOrdersByIdStart;

    @Value("${core.production-orders.by-id.complete.url}")
    private String coreProductionOrdersByIdComplete;

    @Value("${core.production-orders.by-id.cancel.url}")
    private String coreProductionOrdersByIdCancel;

    @Value("${core.production-orders.release-batch.by-stock-id.url}")
    private String coreProductionOrdersReleaseBatchByStockId;

    @Value("${core.retailer.consignment.url}")
    private String coreRetailerConsignment;

    @Value("${core.retailer.vmi.url}")
    private String coreRetailerVmi;

    @Value("${core.retailer.consignment.all.url}")
    private String coreRetailerConsignmentAll;

    @Value("${core.retailer.consignment.by-id.consume.quantity.by-quantity.url}")
    private String coreRetailerConsignmentByIdConsumeQuantityByQuantity;

    @Value("${core.retailer.consignment.by-id.return.quantity.by-quantity.url}")
    private String coreRetailerConsignmentByIdReturnQuantityByQuantity;

    @Value("${core.retailer.consignment.by-id.receive.quantity.by-quantity.url}")
    private String coreRetailerConsignmentByIdReceiveQuantityByQuantity;

    @Value("${core.retailer.vmi.all.url}")
    private String coreRetailerVmiAll;

    @Value("${core.retailer.vmi.by-id.receive.quantity.by-quantity.url}")
    private String coreRetailerVmiByIdReceiveQuantityByQuantity;

    @Value("${core.delivery-appointments.url}")
    private String coreDeliveryAppointments;

    @Value("${core.freight-invoices.url}")
    private String coreFreightInvoices;

    @Value("${core.shipments.url}")
    private String coreShipments;

    @Value("${core.shipments.retailer.url}")
    private String coreShipmentsRetailer;

    @Value("${core.shipments.create.url}")
    private String coreShipmentsCreate;

    @Value("${core.shipments.retailer.by-id.url}")
    private String coreShipmentsRetailerById;

    @Value("${core.shipments.retailer.core.url}")
    private String coreShipmentsRetailerCore;

    @Value("${core.shipments.by-id.update.url}")
    private String coreShipmentsByIdUpdate;

    @Value("${core.shipments.by-id.url}")
    private String coreShipmentsById;

    @Value("${core.shipments.by-id.status.url}")
    private String coreShipmentsByIdStatus;

    @Value("${core.shipments.by-shipment-id.stops.url}")
    private String coreShipmentsByShipmentIdStops;

    @Value("${core.shipments.by-shipment-id.stops.by-stop-id.url}")
    private String coreShipmentsByShipmentIdStopsByStopId;

    @Value("${core.shipments.by-shipment-id.stops.by-stop-id.status.url}")
    private String coreShipmentsByShipmentIdStopsByStopIdStatus;

    @Value("${core.shipments.by-shipment-id.tracking.url}")
    private String coreShipmentsByShipmentIdTracking;

    @Value("${core.shipments.by-shipment-id.tracking.latest.url}")
    private String coreShipmentsByShipmentIdTrackingLatest;

    @Value("${core.shipments.by-shipment-id.documents.url}")
    private String coreShipmentsByShipmentIdDocuments;

    @Value("${core.shipments.documents.by-document-id.url}")
    private String coreShipmentsDocumentsByDocumentId;

    @Value("${core.shipments.by-shipment-id.freight-cost.url}")
    private String coreShipmentsByShipmentIdFreightCost;

    @Value("${core.shipments.all.url}")
    private String coreShipmentsAll;

    @Value("${core.shipments.search.url}")
    private String coreShipmentsSearch;

    @Value("${core.shipments.attention.url}")
    private String coreShipmentsAttention;

    @Value("${core.shipments.overdue.url}")
    private String coreShipmentsOverdue;

    @Value("${core.shipments.by-shipment-id.review.url}")
    private String coreShipmentsByShipmentIdReview;

    @Value("${core.shipments.reviewed.url}")
    private String coreShipmentsReviewed;

    @Value("${core.shipments.reviews.url}")
    private String coreShipmentsReviews;

    @Value("${core.shipments.review-summary.url}")
    private String coreShipmentsReviewSummary;

    @Value("${core.shipments.date-range.url}")
    private String coreShipmentsDateRange;

    @Value("${core.freight-invoices.create.url}")
    private String coreFreightInvoicesCreate;

    @Value("${core.freight-invoices.by-id.url}")
    private String coreFreightInvoicesById;

    @Value("${core.freight-invoices.all.url}")
    private String coreFreightInvoicesAll;

    @Value("${core.freight-invoices.by-id.update.url}")
    private String coreFreightInvoicesByIdUpdate;

    @Value("${core.freight-invoices.by-id.status.newStatus.by-new-status.url}")
    private String coreFreightInvoicesByIdStatusNewStatusByNewStatus;

    @Value("${core.freight-invoices.summary.url}")
    private String coreFreightInvoicesSummary;

    @Value("${core.freight-invoices.by-id.handoff-pms.url}")
    private String coreFreightInvoicesByIdHandoffPms;

    @Value("${core.freight-invoices.by-id.pms-status.url}")
    private String coreFreightInvoicesByIdPmsStatus;

    @Value("${core.freight-invoices.by-id.discrepancy.reason.by-reason.amount.by-amount.url}")
    private String coreFreightInvoicesByIdDiscrepancyReasonByReasonAmountByAmount;

    @Value("${core.delivery-appointments.create.url}")
    private String coreDeliveryAppointmentsCreate;

    @Value("${core.delivery-appointments.by-id.url}")
    private String coreDeliveryAppointmentsById;

    @Value("${core.delivery-appointments.all.url}")
    private String coreDeliveryAppointmentsAll;

    @Value("${core.delivery-appointments.by-id.update.url}")
    private String coreDeliveryAppointmentsByIdUpdate;

    @Value("${core.delivery-appointments.by-id.status.newStatus.by-new-status.url}")
    private String coreDeliveryAppointmentsByIdStatusNewStatusByNewStatus;

    @Value("${core.delivery-appointments.summary.url}")
    private String coreDeliveryAppointmentsSummary;

    @Value("${core.shipments.by-id.pod.url}")
    private String coreShipmentsByIdPod;

    @Value("${core.shipments.supplier.core.url}")
    private String coreShipmentsSupplierCore;

    @Value("${core.shipments.by-logistics-org.url}")
    private String coreShipmentsByLogisticsOrg;

    @Value("${core.supplier.url}")
    private String coreSupplier;

    @Value("${core.suppliers.url}")
    private String coreSuppliers;

    @Value("${core.supplier.account-health.url}")
    private String coreSupplierAccountHealth;

    @Value("${core.supplier.atp.url}")
    private String coreSupplierAtp;

    @Value("${core.supplier.capacity.url}")
    private String coreSupplierCapacity;

    @Value("${core.supplier.catalog.url}")
    private String coreSupplierCatalog;

    @Value("${core.supplier.consignment.url}")
    private String coreSupplierConsignment;

    @Value("${core.supplier.customer-portal.url}")
    private String coreSupplierCustomerPortal;

    @Value("${core.supplier.digital-assets.url}")
    private String coreSupplierDigitalAssets;

    @Value("${core.supplier.forecasts.url}")
    private String coreSupplierForecasts;

    @Value("${core.supplier.orders.url}")
    private String coreSupplierOrders;

    @Value("${core.supplier.price-tiers.url}")
    private String coreSupplierPriceTiers;

    @Value("${core.supplier.quality-certificates.url}")
    private String coreSupplierQualityCertificates;

    @Value("${core.supplier.quotations.url}")
    private String coreSupplierQuotations;

    @Value("${core.supplier.variants.url}")
    private String coreSupplierVariants;

    @Value("${core.supplier.vmi.url}")
    private String coreSupplierVmi;

    @Value("${core.suppliers.qualification.url}")
    private String coreSuppliersQualification;

    @Value("${core.supplier.orders.goods-receipts.url}")
    private String coreSupplierOrdersGoodsReceipts;

    @Value("${core.suppliers.discover.url}")
    private String coreSuppliersDiscover;

    @Value("${core.suppliers.qualify.url}")
    private String coreSuppliersQualify;

    @Value("${core.suppliers.qualification.by-id.url}")
    private String coreSuppliersQualificationById;

    @Value("${core.suppliers.qualifications.url}")
    private String coreSuppliersQualifications;

    @Value("${core.suppliers.qualification.by-id.status.url}")
    private String coreSuppliersQualificationByIdStatus;

    @Value("${core.suppliers.add.url}")
    private String coreSuppliersAdd;

    @Value("${core.suppliers.by-id.url}")
    private String coreSuppliersById;

    @Value("${core.suppliers.all.url}")
    private String coreSuppliersAll;

    @Value("${core.supplier.catalog.create.url}")
    private String coreSupplierCatalogCreate;

    @Value("${core.supplier.catalog.by-id.url}")
    private String coreSupplierCatalogById;

    @Value("${core.supplier.catalog.all.url}")
    private String coreSupplierCatalogAll;

    @Value("${core.supplier.catalog.by-id.update.url}")
    private String coreSupplierCatalogByIdUpdate;

    @Value("${core.supplier.catalog.by-id.status.newStatus.by-new-status.url}")
    private String coreSupplierCatalogByIdStatusNewStatusByNewStatus;

    @Value("${core.supplier.catalog.summary.url}")
    private String coreSupplierCatalogSummary;

    @Value("${core.supplier.variants.create.url}")
    private String coreSupplierVariantsCreate;

    @Value("${core.supplier.variants.by-id.url}")
    private String coreSupplierVariantsById;

    @Value("${core.supplier.variants.all.url}")
    private String coreSupplierVariantsAll;

    @Value("${core.supplier.variants.by-id.update.url}")
    private String coreSupplierVariantsByIdUpdate;

    @Value("${core.supplier.price-tiers.create.url}")
    private String coreSupplierPriceTiersCreate;

    @Value("${core.supplier.price-tiers.by-id.url}")
    private String coreSupplierPriceTiersById;

    @Value("${core.supplier.price-tiers.all.url}")
    private String coreSupplierPriceTiersAll;

    @Value("${core.supplier.price-tiers.by-id.update.url}")
    private String coreSupplierPriceTiersByIdUpdate;

    @Value(
            "${core.supplier.price-tiers.price-for-quantity.catalogId.by-catalog-id.quantity.by-quantity.by-id.url}")
    private String coreSupplierPriceTiersPriceForQuantityCatalogIdByCatalogIdQuantityByQuantityById;

    @Value("${core.supplier.digital-assets.create.url}")
    private String coreSupplierDigitalAssetsCreate;

    @Value("${core.supplier.digital-assets.by-id.url}")
    private String coreSupplierDigitalAssetsById;

    @Value("${core.supplier.digital-assets.all.url}")
    private String coreSupplierDigitalAssetsAll;

    @Value("${core.supplier.digital-assets.by-id.file.url}")
    private String coreSupplierDigitalAssetsByIdFile;

    @Value("${core.supplier.capacity.create.url}")
    private String coreSupplierCapacityCreate;

    @Value("${core.supplier.capacity.by-id.url}")
    private String coreSupplierCapacityById;

    @Value("${core.supplier.capacity.all.url}")
    private String coreSupplierCapacityAll;

    @Value("${core.supplier.capacity.by-id.update.url}")
    private String coreSupplierCapacityByIdUpdate;

    @Value("${core.supplier.capacity.summary.url}")
    private String coreSupplierCapacitySummary;

    @Value("${core.supplier.capacity.availability.url}")
    private String coreSupplierCapacityAvailability;

    @Value("${core.supplier.atp.catalog.by-catalog-id.by-id.url}")
    private String coreSupplierAtpCatalogByCatalogIdById;

    @Value("${core.supplier.atp.product-line.by-id.url}")
    private String coreSupplierAtpProductLineById;

    @Value("${core.supplier.orders.by-id.url}")
    private String coreSupplierOrdersById;

    @Value("${core.supplier.orders.all.url}")
    private String coreSupplierOrdersAll;

    @Value("${core.supplier.orders.by-id.acknowledge.url}")
    private String coreSupplierOrdersByIdAcknowledge;

    @Value("${core.supplier.orders.by-id.fulfillment.url}")
    private String coreSupplierOrdersByIdFulfillment;

    @Value("${core.supplier.orders.by-purchase-order-id.partial-shipment.url}")
    private String coreSupplierOrdersByPurchaseOrderIdPartialShipment;

    @Value("${core.supplier.orders.summary.url}")
    private String coreSupplierOrdersSummary;

    @Value("${core.supplier.quality-certificates.create.url}")
    private String coreSupplierQualityCertificatesCreate;

    @Value("${core.supplier.quality-certificates.by-id.url}")
    private String coreSupplierQualityCertificatesById;

    @Value("${core.supplier.quality-certificates.all.url}")
    private String coreSupplierQualityCertificatesAll;

    @Value("${core.supplier.quotations.create.url}")
    private String coreSupplierQuotationsCreate;

    @Value("${core.supplier.quotations.by-id.url}")
    private String coreSupplierQuotationsById;

    @Value("${core.supplier.quotations.all.url}")
    private String coreSupplierQuotationsAll;

    @Value("${core.supplier.quotations.by-id.update.url}")
    private String coreSupplierQuotationsByIdUpdate;

    @Value("${core.supplier.quotations.by-id.status.newStatus.by-new-status.url}")
    private String coreSupplierQuotationsByIdStatusNewStatusByNewStatus;

    @Value("${core.supplier.quotations.by-id.convert-to-order.url}")
    private String coreSupplierQuotationsByIdConvertToOrder;

    @Value("${core.supplier.quotations.summary.url}")
    private String coreSupplierQuotationsSummary;

    @Value("${core.supplier.forecasts.create.url}")
    private String coreSupplierForecastsCreate;

    @Value("${core.supplier.forecasts.by-id.url}")
    private String coreSupplierForecastsById;

    @Value("${core.supplier.forecasts.all.url}")
    private String coreSupplierForecastsAll;

    @Value("${core.supplier.forecasts.by-id.update.url}")
    private String coreSupplierForecastsByIdUpdate;

    @Value("${core.supplier.forecasts.by-id.status.newStatus.by-new-status.url}")
    private String coreSupplierForecastsByIdStatusNewStatusByNewStatus;

    @Value("${core.supplier.customer-portal.orders.url}")
    private String coreSupplierCustomerPortalOrders;

    @Value("${core.supplier.customer-portal.summary.by-id.url}")
    private String coreSupplierCustomerPortalSummaryById;

    @Value("${core.supplier.account-health.by-buyer-org-id.url}")
    private String coreSupplierAccountHealthByBuyerOrgId;

    @Value("${core.supplier.account-health.all.url}")
    private String coreSupplierAccountHealthAll;

    @Value("${core.supplier.account-health.summary.url}")
    private String coreSupplierAccountHealthSummary;

    @Value("${core.supplier.consignment.create.url}")
    private String coreSupplierConsignmentCreate;

    @Value("${core.supplier.consignment.by-id.url}")
    private String coreSupplierConsignmentById;

    @Value("${core.supplier.consignment.all.url}")
    private String coreSupplierConsignmentAll;

    @Value("${core.supplier.consignment.summary.url}")
    private String coreSupplierConsignmentSummary;

    @Value("${core.supplier.consignment.by-id.adjust.url}")
    private String coreSupplierConsignmentByIdAdjust;

    @Value("${core.supplier.consignment.by-id.update.url}")
    private String coreSupplierConsignmentByIdUpdate;

    @Value("${core.supplier.consignment.by-id.fill.url}")
    private String coreSupplierConsignmentByIdFill;

    @Value("${core.supplier.vmi.create.url}")
    private String coreSupplierVmiCreate;

    @Value("${core.supplier.vmi.by-id.url}")
    private String coreSupplierVmiById;

    @Value("${core.supplier.vmi.all.url}")
    private String coreSupplierVmiAll;

    @Value("${core.supplier.vmi.replenishment-suggestions.url}")
    private String coreSupplierVmiReplenishmentSuggestions;

    @Value("${core.supplier.vmi.by-id.update.url}")
    private String coreSupplierVmiByIdUpdate;

    @Value("${core.supplier.vmi.by-id.replenish.url}")
    private String coreSupplierVmiByIdReplenish;

    @Value("${core.supplier.orders.goods-receipts.all.url}")
    private String coreSupplierOrdersGoodsReceiptsAll;

    @Value("${core.supplier.orders.goods-receipts.by-id.url}")
    private String coreSupplierOrdersGoodsReceiptsById;

    @Value("${core.supplier.invoices.url}")
    private String coreSupplierInvoices;

    @Value("${core.supplier.invoices.create.url}")
    private String coreSupplierInvoicesCreate;

    @Value("${core.supplier.invoices.all.url}")
    private String coreSupplierInvoicesAll;

    @Value("${core.supplier.invoices.by-id.url}")
    private String coreSupplierInvoicesById;

    @Value("${core.supplier.invoices.by-id.update.url}")
    private String coreSupplierInvoicesByIdUpdate;

    @Value("${core.supplier.invoices.by-id.transition.url}")
    private String coreSupplierInvoicesByIdTransition;

    @Value("${core.supplier.logistics-marketplace.url}")
    private String coreSupplierLogisticsMarketplace;

    @Value("${core.supplier.logistics-marketplace.available.url}")
    private String coreSupplierLogisticsMarketplaceAvailable;

    @Value("${core.supplier.logistics-marketplace.partnerships.url}")
    private String coreSupplierLogisticsMarketplacePartnerships;

    @Value("${core.supplier.logistics-marketplace.partnerships.by-id.terminate.url}")
    private String coreSupplierLogisticsMarketplacePartnershipsByIdTerminate;

    @Value("${core.supplier.logistics-marketplace.proposals.url}")
    private String coreSupplierLogisticsMarketplaceProposals;

    @Value("${core.supplier.logistics-marketplace.shipments.url}")
    private String coreSupplierLogisticsMarketplaceShipments;

    @Value("${core.supplier.logistics-marketplace.shipments.by-shipment-id.handover.url}")
    private String coreSupplierLogisticsMarketplaceShipmentsByShipmentIdHandover;

    @Value("${core.supplier.logistics-marketplace.shipments.by-shipment-id.position.url}")
    private String coreSupplierLogisticsMarketplaceShipmentsByShipmentIdPosition;

    @Value("${core.supplier.logistics-marketplace.shipments.by-shipment-id.eta.url}")
    private String coreSupplierLogisticsMarketplaceShipmentsByShipmentIdEta;

    @Value("${core.supplier.logistics-marketplace.quotations.url}")
    private String coreSupplierLogisticsMarketplaceQuotations;

    @Value("${core.supplier.logistics-marketplace.quotations.by-id.url}")
    private String coreSupplierLogisticsMarketplaceQuotationsById;

    @Value("${core.supplier.logistics-marketplace.quotations.by-id.respond.url}")
    private String coreSupplierLogisticsMarketplaceQuotationsByIdRespond;

    @Value("${core.supplier.logistics-marketplace.my-routes.url}")
    private String coreSupplierLogisticsMarketplaceMyRoutes;
}
