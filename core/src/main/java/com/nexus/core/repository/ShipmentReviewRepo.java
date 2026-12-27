package com.nexus.core.repository;

import com.nexus.core.model.entities.ShipmentReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShipmentReviewRepo extends JpaRepository<ShipmentReview, Long> {
    boolean existsByShipmentId(Long shipmentId);

    List<ShipmentReview> findByRetailerOrgId(Long retailerOrgId);

    Page<ShipmentReview> findByRetailerOrgId(Long retailerOrgId, Pageable pageable);
}