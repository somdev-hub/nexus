package com.nexus.core.controller;

import com.nexus.core.annotation.LogActivity;
import com.nexus.core.exception.InvalidCredentialsException;
import com.nexus.core.payload.WarehouseDto;
import com.nexus.core.service.interfaces.WarehouseService;
import com.nexus.core.utils.CommonUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/core/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;
    private final CommonUtils commonUtils;

    @PostMapping("/add")
    @LogActivity("Create Warehouse")
    public ResponseEntity<?> addWarehouse(@Valid @RequestBody WarehouseDto warehouseDto,
                                          @RequestHeader("Authorization") String token) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        // Get organization ID from request context (set by OrganizationContextFilter)
        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        // Set organization ID on the warehouse DTO
        warehouseDto.setOrg(orgId);

        return warehouseService.addWarehouse(warehouseDto);
    }

    @GetMapping("/{id}")
    @LogActivity("Get Warehouse")
    public ResponseEntity<?> getWarehouse(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        // Get organization ID from request context
        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        return warehouseService.getWarehouseByIdAndOrg(id, orgId);
    }

    @GetMapping("/all")
    @LogActivity("Get All Warehouses")
    public ResponseEntity<?> getAllWarehouses(@RequestHeader("Authorization") String token,
                                              @PageableDefault(size = 20) Pageable pageable) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        // Get organization ID from request context
        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        warehouseService.ensureDefaultWarehouses(orgId);
        return warehouseService.getAllWarehousesByOrgId(orgId, pageable);
    }

    @PostMapping("/capacity")
    @LogActivity("Set Production Capacity")
    public ResponseEntity<?> setProductionCapacity(@RequestParam Double capacity,
                                                   @RequestHeader("Authorization") String token) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }
        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }
        return warehouseService.setProductionCapacity(orgId, capacity);
    }

    /**
     * Extract organization ID from request attributes set by
     * OrganizationContextFilter.
     */
    private Long getOrganizationIdFromContext() {
        return com.nexus.core.security.OrganizationContextHolder.getCurrentOrganizationId();
    }

}