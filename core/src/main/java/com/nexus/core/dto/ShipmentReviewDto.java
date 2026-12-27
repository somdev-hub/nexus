package com.nexus.core.dto;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class ShipmentReviewDto {
    private Long reviewId;
    private Long shipmentId;
    private String shipmentNumber;
    private String supplierName;
    private Integer rating;
    private Double qualityScore;
    private Timestamp expectedDelivery;
    private Timestamp actualDelivery;
    private Double expectedQuantity;
    private Double actualQuantity;
    private String comments;
    private Timestamp createdAt;
}