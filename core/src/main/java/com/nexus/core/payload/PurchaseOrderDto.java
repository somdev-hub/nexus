package com.nexus.core.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.sql.Date;
import java.util.List;

@Data
public class PurchaseOrderDto {

    private Long purchaseOrderId;

    @NotBlank(message = "PO number is required")
    private String poNumber;

    // Read alias for poNumber (UI table column).
    private String purchaseOrderNumber;

    // Read alias for createdAt (UI "Order Date" column).
    private java.sql.Timestamp orderDate;

    // Audit trail (UI "Notes & Audit" card). createdAt/updatedAt come from
    // BaseEntity; createdBy/updatedBy carry the acting org's display name
    // (Core has no user auditor, only org context).
    private java.sql.Timestamp createdAt;

    private java.sql.Timestamp updatedAt;

    private String createdBy;

    private String updatedBy;

    private java.sql.Timestamp approvedAt;

    // Supplier-side acknowledgement detail (UI supplier order views).
    // Populated on acknowledgement; null before the supplier acts.
    private String supplierNotes;

    private Date confirmedDeliveryDate;

    private java.sql.Timestamp acknowledgedAt;

    private String acknowledgedBy;

    private java.sql.Timestamp sentToSupplierAt;

    // Shipment progress (supplier order views only; null elsewhere).
    // totalShippedQuantity = Σ shippedQuantity over the PO's partial
    // shipments; remainingQuantity = max(0, ordered - shipped).
    private Double totalShippedQuantity;

    private Double remainingQuantity;

    // Latest dispatch refs (supplier order views only; null when nothing
    // shipped yet). Powers the orders table ASN/Shipment column + POD
    // viewer without a second round-trip.
    private String asnNumber;

    private Long shipmentId;

    private String shipmentNumber;

    private String buyerOrgName;

    private String supplierOrgName;

    private Long supplierOrgId;

    private String supplierName;

    private Integer revisionNumber = 0;

    private Long parentPoId;

    @NotNull(message = "Buyer organization is required")
    private Long buyerOrgId;

    @NotNull(message = "Supplier is required")
    private Long supplierId;

    private Long partnershipId;

    // Quotation this order is converted from (retailer flow). When set, the
    // quotation must be ACCEPTED and is moved to CONVERTED on PO creation.
    private Long sourceQuotationId;

    private String sourceQuotationNumber;

    private com.nexus.core.model.enums.PurchaseOrderStatus status = com.nexus.core.model.enums.PurchaseOrderStatus.DRAFT;

    private Double totalAmount = 0.0;

    private String currency = "USD";

    @NotBlank(message = "Payment terms are required")
    private String paymentTerms;

    private String incoterms;

    @NotNull(message = "Requested delivery date is required")
    private Date requestedDeliveryDate;

    private Date expectedDeliveryDate;

    private String notes;

    private String shippingAddress;

    private String billingAddress;

    private Boolean isBlanketOrder = false;

    private Date blanketStartDate;

    private Date blanketEndDate;

    private String releaseSchedule;

    @NotNull(message = "At least one line item is required")
    @Size(min = 1, message = "At least one line item is required")
    private List<PurchaseOrderLineItemDto> lineItems;

    // Approval workflow fields
    private String approvedBy;

    private String rejectionReason;

    // Approval workflow tracking fields (FR-RET-002)
    private com.nexus.core.model.enums.ApprovalLevel approvalLevel;

    private String requiredApproverLevel;

    private String currentApprover;

    private String approvalDelegatedTo;
}