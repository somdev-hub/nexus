package com.nexus.core.model.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Table(name = "t_goods_receipt_line_items", schema = "core")
public class GoodsReceiptLineItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gr_line_item_id")
    private Long grLineItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goods_receipt_id", referencedColumnName = "goods_receipt_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private GoodsReceipt goodsReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "po_line_item_id", referencedColumnName = "line_item_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PurchaseOrderLineItem poLineItem;

    // Core receipts are material-specific rather than PO-line-specific.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", referencedColumnName = "material_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Material material;

    @Column(name = "description")
    private String description;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Column(name = "quantity_received", precision = 19, scale = 4)
    private BigDecimal quantityReceived;

    @Column(name = "quantity_accepted", precision = 19, scale = 4)
    private BigDecimal quantityAccepted;

    @Column(name = "quantity_rejected", precision = 19, scale = 4)
    private BigDecimal quantityRejected;

    @Column(name = "unit_of_measure")
    private String unitOfMeasure;

    @Column(name = "notes")
    private String notes;

    @Version
    private Long version = 0L;
}