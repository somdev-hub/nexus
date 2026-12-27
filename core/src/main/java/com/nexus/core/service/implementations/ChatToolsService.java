package com.nexus.core.service.implementations;

import com.nexus.core.model.entities.Account;
import com.nexus.core.model.entities.Product;
import com.nexus.core.model.entities.PurchaseOrder;
import com.nexus.core.model.entities.Shipment;
import com.nexus.core.model.entities.Stock;
import com.nexus.core.model.enums.PurchaseOrderStatus;
import com.nexus.core.model.enums.ShipmentStatus;
import com.nexus.core.payload.ChatToolResponse;
import com.nexus.core.payload.ChatToolResponse.Disclosure;
import com.nexus.core.payload.ChatToolResponse.Item;
import com.nexus.core.payload.ChatToolResponse.Scope;
import com.nexus.core.payload.PurchaseOrderDto;
import com.nexus.core.repository.AccountRepo;
import com.nexus.core.repository.ProductRepo;
import com.nexus.core.repository.PurchaseOrderRepo;
import com.nexus.core.repository.ShipmentRepo;
import com.nexus.core.repository.StockRepo;
import com.nexus.core.security.OrganizationContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Aggregation logic behind the chat-only tool surface ({@code /core/chat-tools}).
 *
 * <p>Everything here is scoped by {@link OrganizationContextHolder}, which the security filter
 * populates from a trusted service assertion — never from a request parameter. The methods are
 * intentionally compact: a chat answer is a headline, a few facts and at most five rows.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ChatToolsService {

    private static final int MAX_ITEMS = 5;
    private static final int SCAN_LIMIT = 200;
    private static final SimpleDateFormat DATE = new SimpleDateFormat("yyyy-MM-dd");

    private final PurchaseOrderRepo purchaseOrderRepo;
    private final StockRepo stockRepo;
    private final ProductRepo productRepo;
    private final ShipmentRepo shipmentRepo;
    private final AccountRepo accountRepo;
    private final com.nexus.core.service.interfaces.PurchaseOrderService purchaseOrderService;

    public ChatToolResponse orgOverview() {
        Scope scope = scope();
        Long orgId = scope.orgId();

        List<PurchaseOrder> orders = purchaseOrderRepo
                .findByBuyerOrgAccountId(orgId, PageRequest.of(0, SCAN_LIMIT))
                .getContent();
        List<Stock> stock = stockRepo.findActiveByOrgId(orgId);
        long lowStock = stock.stream().filter(Stock::isBelowReorderPoint).count();
        long openOrders = orders.stream()
                .filter(po -> po.getStatus() != PurchaseOrderStatus.CLOSED
                        && po.getStatus() != PurchaseOrderStatus.CANCELLED
                        && po.getStatus() != PurchaseOrderStatus.PAID)
                .count();
        long inTransit = shipmentsFor(scope).stream()
                .filter(s -> s.getStatus() == ShipmentStatus.IN_TRANSIT)
                .count();

        return ChatToolResponse.builder(scope, Disclosure.SHAREABLE,
                        "Overview for " + scope.orgName())
                .fact("Organisation type", scope.orgType() == null ? "unknown" : scope.orgType())
                .fact("Open purchase orders", openOrders)
                .fact("Low-stock items", lowStock)
                .fact("Shipments in transit", inTransit)
                .nextHint("Ask for pending purchase orders, low stock, or shipments.")
                .build();
    }

    public ChatToolResponse summarizePurchaseOrders(String status) {
        Scope scope = scope();
        PurchaseOrderStatus parsed = parseStatus(status);
        List<PurchaseOrder> orders = parsed == null
                ? purchaseOrderRepo.findByBuyerOrgAccountId(scope.orgId(),
                        PageRequest.of(0, SCAN_LIMIT, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent()
                : purchaseOrderRepo.findByOrgIdAndStatusIn(scope.orgId(), List.of(parsed),
                        PageRequest.of(0, SCAN_LIMIT, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();

        Map<String, Long> counts = new LinkedHashMap<>();
        for (PurchaseOrderStatus value : PurchaseOrderStatus.values()) {
            long count = orders.stream().filter(po -> po.getStatus() == value).count();
            if (count > 0) {
                counts.put(value.name(), count);
            }
        }

        ChatToolResponse.Builder builder = ChatToolResponse.builder(scope, Disclosure.ORG_ONLY,
                        orders.isEmpty()
                                ? "No purchase orders found"
                                : orders.size() + " purchase orders in this view")
                .fact("Total", orders.size());
        counts.forEach(builder::fact);

        orders.stream().limit(MAX_ITEMS).forEach(po -> builder.item(toItem(po)));
        return builder
                .truncated(orders.size() > MAX_ITEMS)
                .nextHint("Ask for a specific PO number for details.")
                .build();
    }

    public ChatToolResponse findPurchaseOrder(String reference) {
        Scope scope = scope();
        Optional<PurchaseOrder> match = purchaseOrderRepo
                .findByPoNumberAndBuyerOrgAccountId(reference, scope.orgId());
        if (match.isEmpty()) {
            return ChatToolResponse.builder(scope, Disclosure.ORG_ONLY,
                            "No purchase order matches \"" + reference + "\"")
                    .nextHint("Ask for the pending purchase orders instead.")
                    .build();
        }
        PurchaseOrder po = match.get();
        return ChatToolResponse.builder(scope, Disclosure.ORG_ONLY,
                        "Purchase order " + po.getPoNumber())
                .fact("Status", po.getStatus() == null ? "unknown" : po.getStatus().name())
                .fact("Total", amount(po))
                .fact("Created", date(po.getCreatedAt()))
                .item(toItem(po))
                .build();
    }

    @SuppressWarnings("unchecked")
    public ChatToolResponse summarizeIncomingOrders(String status) {
        Scope scope = scope();
        if (!"SUPPLIER".equalsIgnoreCase(scope.orgType())) {
            // The supplier view exists only for suppliers. Saying so is safer than returning
            // a buyer's own orders under an "incoming" label.
            return ChatToolResponse.builder(scope, Disclosure.ORG_ONLY,
                            "Incoming orders are only available to supplier organisations")
                    .nextHint("Ask for your own purchase orders instead.")
                    .build();
        }
        Pageable pageable = PageRequest.of(0, SCAN_LIMIT, Sort.by(Sort.Direction.DESC, "createdAt"));
        ResponseEntity<?> response = purchaseOrderService.getIncomingSupplierOrders(status, pageable);
        if (!(response.getBody() instanceof Page<?> page)) {
            return ChatToolResponse.builder(scope, Disclosure.COUNTERPARTY_SAFE,
                            "Incoming orders are not available right now")
                    .build();
        }
        List<PurchaseOrderDto> orders = (List<PurchaseOrderDto>) page.getContent();

        Map<String, Long> counts = new LinkedHashMap<>();
        for (PurchaseOrderDto po : orders) {
            String key = po.getStatus() == null ? "UNKNOWN" : po.getStatus().name();
            counts.merge(key, 1L, Long::sum);
        }

        ChatToolResponse.Builder builder = ChatToolResponse.builder(scope, Disclosure.COUNTERPARTY_SAFE,
                        orders.isEmpty()
                                ? "No orders addressed to you"
                                : orders.size() + " orders addressed to you")
                .fact("Total", orders.size());
        counts.forEach(builder::fact);
        orders.stream().limit(MAX_ITEMS).forEach(po -> builder.item(new Item(
                po.getPoNumber(),
                po.getStatus() == null ? null : po.getStatus().name(),
                date(po.getOrderDate() != null ? po.getOrderDate() : po.getCreatedAt()),
                po.getBuyerOrgName(),
                po.getTotalAmount() == null ? null : po.getTotalAmount() + " " + po.getCurrency(),
                null)));
        return builder
                .truncated(orders.size() > MAX_ITEMS)
                .nextHint("Ask for a specific order number for status details.")
                .build();
    }

    public ChatToolResponse summarizeStock() {
        Scope scope = scope();
        List<Stock> stock = stockRepo.findActiveByOrgId(scope.orgId());
        List<Stock> belowReorder = stock.stream()
                .filter(Stock::isBelowReorderPoint)
                .sorted(Comparator.comparingDouble(s -> zero(s.getQuantityAvailable())))
                .toList();
        double totalOnHand = stock.stream().mapToDouble(s -> zero(s.getQuantityOnHand())).sum();

        ChatToolResponse.Builder builder = ChatToolResponse.builder(scope, Disclosure.ORG_ONLY,
                        belowReorder.isEmpty()
                                ? "Stock levels are healthy"
                                : belowReorder.size() + " items are below their reorder point")
                .fact("Stocked items", stock.size())
                .fact("Total quantity on hand", Math.round(totalOnHand))
                .fact("Below reorder point", belowReorder.size());

        belowReorder.stream().limit(MAX_ITEMS).forEach(s -> builder.item(new Item(
                materialName(s),
                "LOW",
                null,
                null,
                formatQty(s.getQuantityAvailable()) + " available",
                "reorder at " + formatQty(s.getReorderPoint()))));
        return builder
                .truncated(belowReorder.size() > MAX_ITEMS)
                .nextHint("Ask about a specific product for its stock level.")
                .build();
    }

    public ChatToolResponse findProduct(String query) {
        Scope scope = scope();
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Product> products = productRepo
                .findByOrg(scope.orgId(), PageRequest.of(0, 500))
                .getContent()
                .stream()
                .filter(p -> needle.isEmpty()
                        || (p.getName() != null && p.getName().toLowerCase(Locale.ROOT).contains(needle))
                        || (p.getCode() != null && p.getCode().toLowerCase(Locale.ROOT).contains(needle)))
                .toList();
        if (products.isEmpty()) {
            return ChatToolResponse.builder(scope, Disclosure.SHAREABLE,
                            "No product matches \"" + query + "\"")
                    .build();
        }
        ChatToolResponse.Builder builder = ChatToolResponse.builder(scope, Disclosure.SHAREABLE,
                products.size() + " products match \"" + query + "\"");
        products.stream().limit(MAX_ITEMS).forEach(p -> builder.item(new Item(
                p.getName(),
                p.getProductStatus() == null ? null : p.getProductStatus().name(),
                null,
                p.getBrand(),
                p.getSellingPrice() == null ? null : p.getSellingPrice() + " " + p.getCurrency(),
                p.getCode())));
        return builder.truncated(products.size() > MAX_ITEMS).build();
    }

    public ChatToolResponse summarizeShipments() {
        Scope scope = scope();
        List<Shipment> shipments = shipmentsFor(scope);
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Shipment shipment : shipments) {
            String key = shipment.getStatus() == null ? "UNKNOWN" : shipment.getStatus().name();
            counts.merge(key, 1L, Long::sum);
        }
        ChatToolResponse.Builder builder = ChatToolResponse.builder(scope, Disclosure.ORG_ONLY,
                        shipments.isEmpty()
                                ? "No shipments found"
                                : shipments.size() + " shipments")
                .fact("Total", shipments.size());
        counts.forEach(builder::fact);
        shipments.stream()
                .sorted((a, b) -> {
                    java.sql.Timestamp left = a.getCreatedAt();
                    java.sql.Timestamp right = b.getCreatedAt();
                    if (left == null && right == null) {
                        return 0;
                    }
                    if (left == null) {
                        return 1;
                    }
                    if (right == null) {
                        return -1;
                    }
                    return right.compareTo(left);
                })
                .limit(MAX_ITEMS)
                .forEach(s -> builder.item(new Item(
                        s.getShipmentNumber(),
                        s.getStatus() == null ? null : s.getStatus().name(),
                        date(s.getDeliveryDate() != null ? s.getDeliveryDate() : s.getPickupDate()),
                        counterparty(s),
                        null,
                        null)));
        return builder.truncated(shipments.size() > MAX_ITEMS)
                .nextHint("Ask for a shipment number for tracking details.")
                .build();
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    private List<Shipment> shipmentsFor(Scope scope) {
        Pageable pageable = PageRequest.of(0, SCAN_LIMIT);
        String orgType = scope.orgType() == null ? "" : scope.orgType().toUpperCase(Locale.ROOT);
        Page<Shipment> page = switch (orgType) {
            case "SUPPLIER" -> shipmentRepo.findBySupplierOrgAccountId(scope.orgId(), pageable);
            case "LOGISTICS" -> shipmentRepo.findByLogisticsOrgAccountId(scope.orgId(), pageable);
            case "RETAILER" -> shipmentRepo.findByRetailerOrgAccountId(scope.orgId(), pageable);
            default -> shipmentRepo.findByRetailerOrgAccountId(scope.orgId(), pageable);
        };
        return page.getContent();
    }

    private Scope scope() {
        Long orgId = OrganizationContextHolder.requireOrganizationId();
        String orgType = OrganizationContextHolder.getCurrentOrganizationType();
        String orgName = accountRepo.findByAccountId(orgId)
                .map(Account::getName)
                .orElse("Organisation " + orgId);
        return new Scope(orgId, orgName, orgType);
    }

    private PurchaseOrderStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return PurchaseOrderStatus.valueOf(status.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Item toItem(PurchaseOrder po) {
        return new Item(
                po.getPoNumber(),
                po.getStatus() == null ? null : po.getStatus().name(),
                date(po.getCreatedAt()),
                supplierName(po),
                amount(po),
                null);
    }

    private String amount(PurchaseOrder po) {
        if (po.getTotalAmount() == null) {
            return null;
        }
        return po.getTotalAmount() + (po.getCurrency() == null ? "" : " " + po.getCurrency());
    }

    private String supplierName(PurchaseOrder po) {
        try {
            if (po.getSupplierOrg() != null) {
                return po.getSupplierOrg().getName();
            }
            if (po.getSupplier() != null) {
                return po.getSupplier().getBusinessName();
            }
        } catch (Exception ignored) {
            // lazy associations may be unavailable outside a session; the reference still renders
        }
        return null;
    }

    private String counterparty(Shipment shipment) {
        try {
            if (shipment.getSupplierOrg() != null) {
                return shipment.getSupplierOrg().getName();
            }
            if (shipment.getRetailerOrg() != null) {
                return shipment.getRetailerOrg().getName();
            }
        } catch (Exception ignored) {
            // ignore lazy association failures
        }
        return null;
    }

    private String materialName(Stock stock) {
        try {
            if (stock.getMaterial() != null) {
                return stock.getMaterial().getName();
            }
        } catch (Exception ignored) {
            // ignore
        }
        return "Item";
    }

    private String date(java.util.Date value) {
        return value == null ? null : DATE.format(value);
    }

    private double zero(Double value) {
        return value == null ? 0d : value;
    }

    private String formatQty(Double value) {
        if (value == null) {
            return "0";
        }
        return value == Math.rint(value) ? String.valueOf(value.longValue()) : String.valueOf(value);
    }
}
