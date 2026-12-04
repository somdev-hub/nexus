package com.nexus.core.payload;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.sql.Timestamp;

@Data
public class PartnershipInvitationDto {
    // Primary key — must be present so clients can accept/reject/withdraw
    // a specific invitation. (Its absence used to make the UI send NaN ids.)
    private Long invitationId;

    // Set server-side from OrganizationContextHolder in PartnershipInvitationService;
    // must not be required from the client or @Valid rejects every create.
    private Long invitingOrg;

    @NotNull(message = "Invited organization is required")
    private Long invitedOrg;

    private com.nexus.core.model.enums.PartnershipInvitationStatus status;

    private String partnershipContext;

    private String proposedTerms;

    // SHORT_TERM | LONG_TERM for supplier-logistics proposals.
    private String partnershipTermType;

    // LONG_TERM settlement frequency: WEEKLY or MONTHLY.
    private String paymentFrequency;

    private Timestamp validityStart;

    private Timestamp validityEnd;

    private Long linkedCapacityForecastId;

    // LONG_TERM wish list defined by the supplier.
    private String desiredRoutesJson;

    private Double desiredCapacity;

    private String desiredCapacityUnit;

    private Double proposedDiscountRate;

    private Timestamp invitedAt;

    private Timestamp respondedAt;

    private Timestamp expiresAt;

    private String invitedBy;

    private String respondedBy;

    private String rejectionReason;

    private Long retailerSupplierId;

    private Timestamp createdAt;

    private Timestamp updatedAt;

    private Integer version;
}