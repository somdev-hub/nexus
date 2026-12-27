package com.nexus.core.service.interfaces;

import com.nexus.core.payload.WarehouseDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface WarehouseService {
    public ResponseEntity<?> addWarehouse(WarehouseDto warehouseDto);

    public ResponseEntity<?> getWarehouseByIdAndOrg(Long id, Long orgId);

    public ResponseEntity<?> getAllWarehousesByOrgId(Long orgId, Pageable pageable);

    public ResponseEntity<?> ensureDefaultWarehouses(Long orgId);

    public ResponseEntity<?> setProductionCapacity(Long orgId, Double capacity);
}