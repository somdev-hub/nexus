package com.nexus.core.repository;

import com.nexus.core.model.entities.CapacityReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CapacityReservationRepo extends JpaRepository<CapacityReservation, Long> {

    List<CapacityReservation> findBySourceTypeAndSourceIdAndIsActiveTrue(String sourceType, Long sourceId);
}
