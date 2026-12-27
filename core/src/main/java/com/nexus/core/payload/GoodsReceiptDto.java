package com.nexus.core.payload;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.sql.Date;
import java.util.List;

@Data
public class GoodsReceiptDto {

    private Long goodsReceiptId;

    // Auto-generated server-side when blank (GR-<epoch millis>).
    private String grNumber;

    @NotNull(message = "Purchase order or shipment is required")
    private Long purchaseOrderId;

    private Long shipmentId;

    private Long asnId;

    @NotNull(message = "Supplier is required")
    private Long supplierId;

    private com.nexus.core.model.enums.GoodsReceiptStatus status = com.nexus.core.model.enums.GoodsReceiptStatus.DRAFT;

    @NotNull(message = "Received date is required")
    private Date receivedDate;

    private String deliveryNoteNumber;

    private String carrier;

    private String trackingNumber;

    private String notes;

    @NotNull(message = "At least one line item is required")
    @Size(min = 1, message = "At least one line item is required")
    private List<GoodsReceiptLineItemDto> lineItems;
}