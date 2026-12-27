package com.nexus.core.service.interfaces;

import com.nexus.core.payload.StockMovementDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.sql.Timestamp;

/**
 * Service interface for StockMovement operations.
 * Provides audit trail for inventory movements.
 */
public interface StockMovementService {

    ResponseEntity<?> addStockMovement(StockMovementDto movementDto);

    ResponseEntity<?> getStockMovementById(Long id);

    ResponseEntity<?> getMovementsByOrg(Long stockId, Long warehouseId, String type, String referenceType,
                                        Long referenceId, String batchNumber, Timestamp beforeDate, Timestamp start, Timestamp end, Long materialId,
                                        Pageable pageable);

    ResponseEntity<?> getMovementSummary(Timestamp start, Timestamp end);
}