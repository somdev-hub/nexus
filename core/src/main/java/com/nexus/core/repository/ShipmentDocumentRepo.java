package com.nexus.core.repository;

import com.nexus.core.model.entities.ShipmentDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentDocumentRepo extends JpaRepository<ShipmentDocument, Long> {

    Page<ShipmentDocument> findByShipmentShipmentId(Long shipmentId, Pageable pageable);

    Page<ShipmentDocument> findByShipmentShipmentIdAndDocumentType(Long shipmentId,
                                                                   com.nexus.core.model.enums.ShipmentDocumentType documentType, Pageable pageable);
}