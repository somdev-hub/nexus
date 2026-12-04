package com.nexus.core.model.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.sql.Date;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Table(name = "t_production_capacity_calendar", schema = "core")
public class ProductionCapacityCalendar extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "capacity_id")
    private Long capacityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_org_id", referencedColumnName = "account_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Account supplierOrg;

    // Catalog item this capacity period covers. Supersedes the legacy
    // free-text productLine: new rows always reference a catalog item,
    // legacy rows keep only productLine.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_id", referencedColumnName = "catalog_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private SupplierCatalog catalog;

    // Optional: restrict the period to one variant of the catalog item.
    // Null = the capacity applies to all variants of the item.
    @Column(name = "variant_id")
    private Long variantId;

    @Column(name = "product_line")
    private String productLine;

    @Column(name = "period_start", nullable = false)
    private Date periodStart;

    @Column(name = "period_end", nullable = false)
    private Date periodEnd;

    @Column(name = "shift")
    private String shift;

    @Column(name = "available_capacity")
    private Double availableCapacity = 0.0;

    @Column(name = "allocated_capacity")
    private Double allocatedCapacity = 0.0;

    @Column(name = "unit")
    private String unit = "UNITS";

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
