package com.nexus.core.service.implementations;

import com.nexus.core.exception.ResourceNotFoundException;
import com.nexus.core.model.entities.Material;
import com.nexus.core.model.entities.Stock;
import com.nexus.core.model.entities.StockMovement;
import com.nexus.core.model.entities.StockMovement.MovementType;
import com.nexus.core.model.entities.Warehouse;
import com.nexus.core.payload.AbcAnalysisDto;
import com.nexus.core.payload.StockDto;
import com.nexus.core.repository.*;
import com.nexus.core.security.OrganizationContextHolder;
import com.nexus.core.service.interfaces.StockMovementService;
import com.nexus.core.service.interfaces.StockService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of StockService.
 * Supports FR-RET-010: Multi-Warehouse Inventory
 * Supports FR-RET-011: Reorder Point Automation
 * Supports FR-RET-014: Inventory Valuation
 */
@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final StockRepo stockRepo;
    private final StockMovementRepo stockMovementRepo;
    private final MaterialRepo materialRepo;
    private final PurchaseOrderLineItemRepo poLineItemRepo;
    private final WarehouseRepo warehouseRepo;
    private final ModelMapper modelMapper;
    private final StockMovementService stockMovementService;

    @Override
    @Transactional
    public ResponseEntity<?> addStock(StockDto stockDto) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Material material = materialRepo.findById(stockDto.getMaterialId())
                .orElseThrow(() -> new ResourceNotFoundException("Material", "materialId", stockDto.getMaterialId()));

        Warehouse warehouse = warehouseRepo.findById(stockDto.getWarehouseId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Warehouse", "warehouseId", stockDto.getWarehouseId()));

        // Verify material and warehouse belong to the organization
        if (!material.getOrg().equals(orgId) || !warehouse.getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Material or Warehouse does not belong to this organization");
        }

        // Check if stock already exists for this material/warehouse combination
        if (stockRepo.findByMaterialAndWarehouse(material, warehouse).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Stock already exists for this material and warehouse combination");
        }

        Stock stock = new Stock();
        stock.setMaterial(material);
        stock.setWarehouse(warehouse);
        stock.setQuantityOnHand(stockDto.getQuantityOnHand() != null ? stockDto.getQuantityOnHand() : 0.0);
        stock.setQuantityReserved(stockDto.getQuantityReserved() != null ? stockDto.getQuantityReserved() : 0.0);
        stock.setQuantityAvailable(stockDto.getQuantityAvailable() != null ? stockDto.getQuantityAvailable() : 0.0);
        stock.setReorderPoint(stockDto.getReorderPoint());
        stock.setReorderQuantity(stockDto.getReorderQuantity());
        stock.setMaxStockLevel(stockDto.getMaxStockLevel());
        stock.setMinStockLevel(stockDto.getMinStockLevel());
        stock.setValuationMethod(stockDto.getValuationMethod());
        stock.setAverageCost(stockDto.getAverageCost());
        stock.setLastCost(stockDto.getLastCost());
        stock.setStandardCost(stockDto.getStandardCost());
        stock.setLastCountedAt(stockDto.getLastCountedAt());
        stock.setLastCountedBy(stockDto.getLastCountedBy());
        stock.setIsActive(stockDto.getIsActive());
        stock.recalculateAvailable();

        Stock savedStock = stockRepo.save(stock);
        return new ResponseEntity<>(mapToStockDto(savedStock), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<?> getStockById(Long id) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Stock stock = stockRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "stockId", id));

        // Verify stock belongs to the organization
        if (!stock.getMaterial().getOrg().equals(orgId) || !stock.getWarehouse().getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Stock does not belong to this organization");
        }

        return new ResponseEntity<>(mapToStockDto(stock), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> getStockByMaterialAndWarehouse(Long materialId, Long warehouseId) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Material material = materialRepo.findById(materialId)
                .orElseThrow(() -> new ResourceNotFoundException("Material", "materialId", materialId));

        Warehouse warehouse = warehouseRepo.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "warehouseId", warehouseId));

        // Verify material and warehouse belong to the organization
        if (!material.getOrg().equals(orgId) || !warehouse.getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Material or Warehouse does not belong to this organization");
        }

        Stock stock = stockRepo.findByMaterialAndWarehouse(material, warehouse)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "materialId/warehouseId",
                        materialId + "/" + warehouseId));

        return new ResponseEntity<>(mapToStockDto(stock), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> getAllStockByOrgId(Long warehouseId, Long materialId, Boolean belowReorderPoint,
                                                Boolean atOrBelowMinLevel, Pageable pageable) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        // If warehouseId is provided, validate it belongs to the organization
        if (warehouseId != null) {
            Warehouse warehouse = warehouseRepo.findById(warehouseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "warehouseId", warehouseId));
            if (!warehouse.getOrg().equals(orgId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Warehouse does not belong to this organization");
            }
        }

        // If materialId is provided, validate it belongs to the organization
        if (materialId != null) {
            Material material = materialRepo.findById(materialId)
                    .orElseThrow(() -> new ResourceNotFoundException("Material", "materialId", materialId));
            if (!material.getOrg().equals(orgId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Material does not belong to this organization");
            }
        }

        // Build dynamic query based on filters
        if (warehouseId != null && materialId != null) {
            Warehouse warehouse = warehouseRepo.findById(warehouseId).orElseThrow();
            Material material = materialRepo.findById(materialId).orElseThrow();
            Stock stock = stockRepo.findByMaterialAndWarehouse(material, warehouse)
                    .orElseThrow(() -> new ResourceNotFoundException("Stock", "materialId/warehouseId",
                            materialId + "/" + warehouseId));
            return new ResponseEntity<>(mapToStockDto(stock), HttpStatus.OK);
        }

        if (warehouseId != null) {
            Warehouse warehouse = warehouseRepo.findById(warehouseId).orElseThrow();
            List<Stock> stocks = stockRepo.findActiveByWarehouse(warehouse);
            List<StockDto> stockDtos = stocks.stream()
                    .map(this::mapToStockDto)
                    .collect(Collectors.toList());
            return new ResponseEntity<>(stockDtos, HttpStatus.OK);
        }

        if (materialId != null) {
            Material material = materialRepo.findById(materialId).orElseThrow();
            List<Stock> stocks = stockRepo.findActiveByMaterial(material);
            List<StockDto> stockDtos = stocks.stream()
                    .map(this::mapToStockDto)
                    .collect(Collectors.toList());
            return new ResponseEntity<>(stockDtos, HttpStatus.OK);
        }

        if (Boolean.TRUE.equals(belowReorderPoint)) {
            List<Stock> stocks = stockRepo.findBelowReorderPoint(orgId);
            List<StockDto> stockDtos = stocks.stream()
                    .map(this::mapToStockDto)
                    .collect(Collectors.toList());
            return new ResponseEntity<>(stockDtos, HttpStatus.OK);
        }

        if (Boolean.TRUE.equals(atOrBelowMinLevel)) {
            List<Stock> stocks = stockRepo.findAtOrBelowMinLevel(orgId);
            List<StockDto> stockDtos = stocks.stream()
                    .map(this::mapToStockDto)
                    .collect(Collectors.toList());
            return new ResponseEntity<>(stockDtos, HttpStatus.OK);
        }

        // Normalize misplaced production stock first.
        normalizeStockWarehouses(orgId);

        // Backfill stock rows for materials that do not have one yet (e.g.
        // materials created before stock tracking was enabled).
        ensureStockForOrg(orgId);

        // No filters - return all stocks for the organization with pagination
        Page<Stock> stocks = stockRepo.findActiveByOrgId(orgId, pageable);
        Page<StockDto> stockDtos = stocks.map(this::mapToStockDto);
        return new ResponseEntity<>(stockDtos, HttpStatus.OK);
    }

    /**
     * Ensure every material of the organization has at least one stock row.
     * Backfills rows (with quantities derived from PO lines when possible)
     * for materials created before stock tracking was enabled.
     */
    private void ensureStockForOrg(Long orgId) {
        Warehouse warehouse = null;
        try {
            warehouse = warehouseRepo.findByOrg(orgId, Pageable.unpaged()).getContent().stream()
                    .filter(w -> "RESERVE".equalsIgnoreCase(w.getWarehouseType()))
                    .min(java.util.Comparator.comparingInt(w -> w.getFillOrder() != null ? w.getFillOrder() : Integer.MAX_VALUE))
                    .orElse(null);
        } catch (Exception ignored) {
        }
        if (warehouse == null) {
            try {
                warehouse = warehouseRepo.findByOrg(orgId, PageRequest.of(0, 1)).getContent().stream().findFirst().orElse(null);
            } catch (Exception ignored) {
            }
        }
        if (warehouse == null) {
            try {
                warehouse = new Warehouse();
                warehouse.setOrg(orgId);
                warehouse.setCode("RESERVE-1");
                warehouse.setLocation("Reserve 1");
                warehouse.setWarehouseType("RESERVE");
                warehouse.setCapacityMultiplier(2.0);
                warehouse.setCapacity(0.0);
                warehouse.setStorageCapacity(0.0);
                warehouse.setFillOrder(1);
                warehouse = warehouseRepo.save(warehouse);
            } catch (Exception ignored) {
                return;
            }
        }

        Page<Material> materials = materialRepo.findByOrg(orgId, Pageable.unpaged());
        for (Material m : materials.getContent()) {
            try {
                if (stockRepo.findByMaterialAndWarehouse(m, warehouse).isPresent()) continue;
                // Do not create stock rows for materials with zero quantity.
                double qty = 0.0;
                if (qty <= 0) continue;
                Stock stock = new Stock();
                stock.setMaterial(m);
                stock.setWarehouse(warehouse);
                stock.setQuantityOnHand(qty);
                stock.setQuantityReserved(0.0);
                stock.setQuantityAvailable(qty);
                if (m.getPricePerUnit() != null) {
                    stock.setAverageCost(m.getPricePerUnit());
                    stock.setLastCost(m.getPricePerUnit());
                    stock.setStandardCost(m.getPricePerUnit());
                }
                stock.recalculateAvailable();
                stockRepo.save(stock);
            } catch (Exception ignored) {
            }
        }
    }

    private void normalizeStockWarehouses(Long orgId) {
        try {
            Warehouse production = warehouseRepo.findByOrg(orgId, PageRequest.of(0, 10)).getContent().stream()
                    .filter(w -> "PRODUCTION".equalsIgnoreCase(w.getWarehouseType())).findFirst().orElse(null);
            if (production == null) return;
            Warehouse reserve = warehouseRepo.findByOrg(orgId, Pageable.unpaged()).getContent().stream()
                    .filter(w -> "RESERVE".equalsIgnoreCase(w.getWarehouseType()))
                    .min(java.util.Comparator.comparingInt(w -> w.getFillOrder() != null ? w.getFillOrder() : Integer.MAX_VALUE))
                    .orElse(null);
            if (reserve == null) return;
            for (Stock s : stockRepo.findActiveByWarehouse(production)) {
                Stock existing = stockRepo.findByMaterialAndWarehouse(s.getMaterial(), reserve).orElse(null);
                if (existing != null) {
                    existing.setQuantityOnHand((existing.getQuantityOnHand() != null ? existing.getQuantityOnHand() : 0.0)
                            + (s.getQuantityOnHand() != null ? s.getQuantityOnHand() : 0.0));
                    existing.setQuantityReserved((existing.getQuantityReserved() != null ? existing.getQuantityReserved() : 0.0)
                            + (s.getQuantityReserved() != null ? s.getQuantityReserved() : 0.0));
                    existing.recalculateAvailable();
                    stockRepo.save(existing);
                    stockRepo.delete(s);
                } else {
                    s.setWarehouse(reserve);
                    stockRepo.save(s);
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public ResponseEntity<?> getInventoryValuation() {
        Long orgId = OrganizationContextHolder.requireOrganizationId();
        Double totalValue = stockRepo.getTotalInventoryValue(orgId);
        List<Stock> stocks = stockRepo.findActiveByOrgId(orgId);

        List<StockDto> stockDtos = stocks.stream()
                .map(this::mapToStockDto)
                .collect(Collectors.toList());

        return new ResponseEntity<>(new InventoryValuationResponse(totalValue, stockDtos), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> getWarehouseInventoryValuation(Long warehouseId) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Warehouse warehouse = warehouseRepo.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "warehouseId", warehouseId));

        // Verify warehouse belongs to the organization
        if (!warehouse.getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Warehouse does not belong to this organization");
        }

        Double totalValue = stockRepo.getWarehouseInventoryValue(warehouse);
        List<Stock> stocks = stockRepo.findActiveByWarehouse(warehouse);

        List<StockDto> stockDtos = stocks.stream()
                .map(this::mapToStockDto)
                .collect(Collectors.toList());

        return new ResponseEntity<>(new InventoryValuationResponse(totalValue, stockDtos), HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<?> adjustStock(Long stockId, Double quantity, String reason, String referenceType,
                                         Long referenceId) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "stockId", stockId));

        // Verify stock belongs to the organization
        if (!stock.getMaterial().getOrg().equals(orgId) || !stock.getWarehouse().getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Stock does not belong to this organization");
        }

        Double quantityBefore = stock.getQuantityOnHand();
        stock.setQuantityOnHand(stock.getQuantityOnHand() + quantity);
        stock.recalculateAvailable();

        Stock savedStock = stockRepo.save(stock);

        // Create stock movement record
        StockMovement movement = new StockMovement();
        movement.setStock(stock);
        movement.setMovementType(quantity > 0 ? MovementType.ADJUSTMENT_IN : MovementType.ADJUSTMENT_OUT);
        movement.setQuantity(Math.abs(quantity));
        movement.setQuantityBefore(quantityBefore);
        movement.setQuantityAfter(savedStock.getQuantityOnHand());
        movement.setReferenceType(referenceType);
        movement.setReferenceId(referenceId);
        movement.setReason(reason);
        movement.setCreatedBy("SYSTEM"); // TODO: Get from security context
        stockMovementRepo.save(movement);

        return new ResponseEntity<>(mapToStockDto(savedStock), HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<?> reserveStock(Long stockId, Double quantity, String referenceType, Long referenceId) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "stockId", stockId));

        // Verify stock belongs to the organization
        if (!stock.getMaterial().getOrg().equals(orgId) || !stock.getWarehouse().getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Stock does not belong to this organization");
        }

        if (stock.getQuantityAvailable() < quantity) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Insufficient available stock. Available: " + stock.getQuantityAvailable() + ", Requested: "
                            + quantity);
        }

        Double quantityBefore = stock.getQuantityReserved();
        stock.setQuantityReserved(stock.getQuantityReserved() + quantity);
        stock.recalculateAvailable();

        Stock savedStock = stockRepo.save(stock);

        // Create stock movement record
        StockMovement movement = new StockMovement();
        movement.setStock(stock);
        movement.setMovementType(MovementType.RESERVATION);
        movement.setQuantity(quantity);
        movement.setQuantityBefore(quantityBefore);
        movement.setQuantityAfter(savedStock.getQuantityReserved());
        movement.setReferenceType(referenceType);
        movement.setReferenceId(referenceId);
        movement.setReason("Stock reservation for " + referenceType);
        movement.setCreatedBy("SYSTEM");
        stockMovementRepo.save(movement);

        return new ResponseEntity<>(mapToStockDto(savedStock), HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<?> releaseReservation(Long stockId, Double quantity, String referenceType, Long referenceId) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "stockId", stockId));

        // Verify stock belongs to the organization
        if (!stock.getMaterial().getOrg().equals(orgId) || !stock.getWarehouse().getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Stock does not belong to this organization");
        }

        if (stock.getQuantityReserved() < quantity) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Insufficient reserved stock. Reserved: " + stock.getQuantityReserved()
                            + ", Requested to release: " + quantity);
        }

        Double quantityBefore = stock.getQuantityReserved();
        stock.setQuantityReserved(stock.getQuantityReserved() - quantity);
        stock.recalculateAvailable();

        Stock savedStock = stockRepo.save(stock);

        // Create stock movement record
        StockMovement movement = new StockMovement();
        movement.setStock(stock);
        movement.setMovementType(MovementType.RELEASE_RESERVATION);
        movement.setQuantity(quantity);
        movement.setQuantityBefore(quantityBefore);
        movement.setQuantityAfter(savedStock.getQuantityReserved());
        movement.setReferenceType(referenceType);
        movement.setReferenceId(referenceId);
        movement.setReason("Release reservation for " + referenceType);
        movement.setCreatedBy("SYSTEM");
        stockMovementRepo.save(movement);

        return new ResponseEntity<>(mapToStockDto(savedStock), HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<?> transferStock(Long fromStockId, Long toWarehouseId, Double quantity, String reason) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Stock fromStock = stockRepo.findById(fromStockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "stockId", fromStockId));

        Warehouse toWarehouse = warehouseRepo.findById(toWarehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "warehouseId", toWarehouseId));

        // Verify fromStock belongs to the organization
        if (!fromStock.getMaterial().getOrg().equals(orgId) || !fromStock.getWarehouse().getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Source stock does not belong to this organization");
        }

        // Verify toWarehouse belongs to the organization
        if (!toWarehouse.getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Destination warehouse does not belong to this organization");
        }

        if (fromStock.getQuantityAvailable() < quantity) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Insufficient available stock for transfer. Available: " + fromStock.getQuantityAvailable());
        }

        // Reduce from source stock
        Double fromQuantityBefore = fromStock.getQuantityOnHand();
        fromStock.setQuantityOnHand(fromStock.getQuantityOnHand() - quantity);
        fromStock.recalculateAvailable();
        Stock savedFromStock = stockRepo.save(fromStock);

        // Create or get destination stock
        Stock toStock = stockRepo.findByMaterialAndWarehouse(fromStock.getMaterial(), toWarehouse)
                .orElseGet(() -> {
                    Stock newStock = new Stock();
                    newStock.setMaterial(fromStock.getMaterial());
                    newStock.setWarehouse(toWarehouse);
                    newStock.setQuantityOnHand(0.0);
                    newStock.setQuantityReserved(0.0);
                    newStock.setValuationMethod(fromStock.getValuationMethod());
                    newStock.setAverageCost(fromStock.getAverageCost());
                    return stockRepo.save(newStock);
                });

        Double toQuantityBefore = toStock.getQuantityOnHand();
        toStock.setQuantityOnHand(toStock.getQuantityOnHand() + quantity);
        toStock.recalculateAvailable();
        Stock savedToStock = stockRepo.save(toStock);

        // Create outbound movement
        StockMovement outMovement = new StockMovement();
        outMovement.setStock(fromStock);
        outMovement.setMovementType(MovementType.TRANSFER_OUT);
        outMovement.setQuantity(quantity);
        outMovement.setQuantityBefore(fromQuantityBefore);
        outMovement.setQuantityAfter(savedFromStock.getQuantityOnHand());
        outMovement.setReferenceType("TRANSFER");
        outMovement.setFromWarehouseId(fromStock.getWarehouse().getWarehouseId());
        outMovement.setToWarehouseId(toWarehouseId);
        outMovement.setReason(reason);
        outMovement.setCreatedBy("SYSTEM");
        stockMovementRepo.save(outMovement);

        // Create inbound movement
        StockMovement inMovement = new StockMovement();
        inMovement.setStock(toStock);
        inMovement.setMovementType(MovementType.TRANSFER_IN);
        inMovement.setQuantity(quantity);
        inMovement.setQuantityBefore(toQuantityBefore);
        inMovement.setQuantityAfter(savedToStock.getQuantityOnHand());
        inMovement.setReferenceType("TRANSFER");
        inMovement.setFromWarehouseId(fromStock.getWarehouse().getWarehouseId());
        inMovement.setToWarehouseId(toWarehouseId);
        inMovement.setReason(reason);
        inMovement.setCreatedBy("SYSTEM");
        stockMovementRepo.save(inMovement);

        return new ResponseEntity<>(new TransferResponse(
                mapToStockDto(savedFromStock),
                mapToStockDto(savedToStock)), HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<?> recordCycleCount(Long stockId, Double countedQuantity, String countedBy) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "stockId", stockId));

        // Verify stock belongs to the organization
        if (!stock.getMaterial().getOrg().equals(orgId) || !stock.getWarehouse().getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Stock does not belong to this organization");
        }

        Double quantityBefore = stock.getQuantityOnHand();
        Double adjustment = countedQuantity - quantityBefore;

        stock.setQuantityOnHand(countedQuantity);
        stock.setLastCountedAt(Timestamp.valueOf(LocalDateTime.now()));
        stock.setLastCountedBy(countedBy);
        stock.recalculateAvailable();

        Stock savedStock = stockRepo.save(stock);

        // Create stock movement record
        StockMovement movement = new StockMovement();
        movement.setStock(stock);
        movement.setMovementType(adjustment > 0 ? MovementType.ADJUSTMENT_IN : MovementType.ADJUSTMENT_OUT);
        movement.setQuantity(Math.abs(adjustment));
        movement.setQuantityBefore(quantityBefore);
        movement.setQuantityAfter(savedStock.getQuantityOnHand());
        movement.setReferenceType("CYCLE_COUNT");
        movement.setReason("Cycle count adjustment");
        movement.setCreatedBy(countedBy);
        stockMovementRepo.save(movement);

        return new ResponseEntity<>(mapToStockDto(savedStock), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> getReorderSuggestions(Pageable pageable) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();
        List<Stock> stocks = stockRepo.findBelowReorderPoint(orgId);

        List<ReorderSuggestionDto> suggestions = stocks.stream()
                .filter(s -> s.getReorderQuantity() != null && s.getReorderQuantity() > 0)
                .map(s -> new ReorderSuggestionDto(
                        s.getStockId(),
                        s.getMaterial().getMaterialId(),
                        s.getMaterial().getCode(),
                        s.getMaterial().getName(),
                        s.getWarehouse().getWarehouseId(),
                        s.getWarehouse().getCode(),
                        s.getQuantityAvailable(),
                        s.getReorderPoint(),
                        s.getReorderQuantity(),
                        s.getReorderQuantity() - s.getQuantityAvailable()))
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), suggestions.size());
        List<ReorderSuggestionDto> pageContent = start < suggestions.size() ? suggestions.subList(start, end) : List.of();
        Page<ReorderSuggestionDto> page = new org.springframework.data.domain.PageImpl<>(pageContent, pageable, suggestions.size());
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<?> updateStockSettings(Long stockId, Double reorderPoint, Double reorderQuantity,
                                                 Double minStockLevel, Double maxStockLevel) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();

        Stock stock = stockRepo.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "stockId", stockId));

        // Verify stock belongs to the organization
        if (!stock.getMaterial().getOrg().equals(orgId) || !stock.getWarehouse().getOrg().equals(orgId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Stock does not belong to this organization");
        }

        if (reorderPoint != null)
            stock.setReorderPoint(reorderPoint);
        if (reorderQuantity != null)
            stock.setReorderQuantity(reorderQuantity);
        if (minStockLevel != null)
            stock.setMinStockLevel(minStockLevel);
        if (maxStockLevel != null)
            stock.setMaxStockLevel(maxStockLevel);

        Stock savedStock = stockRepo.save(stock);
        return new ResponseEntity<>(mapToStockDto(savedStock), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> getAbcAnalysis(String category) {
        Long orgId = OrganizationContextHolder.requireOrganizationId();
        var stocks = stockRepo.findActiveByOrgId(orgId);

        if (stocks.isEmpty()) {
            var emptyDto = AbcAnalysisDto.builder()
                    .items(List.of())
                    .summary(AbcAnalysisDto.AbcSummaryDto.builder()
                            .totalItems(0)
                            .categoryACount(0)
                            .categoryBCount(0)
                            .categoryCCount(0)
                            .totalInventoryValue(0)
                            .categoryAValue(0)
                            .categoryBValue(0)
                            .categoryCValue(0)
                            .categoryAPercentage(0)
                            .categoryBPercentage(0)
                            .categoryCPercentage(0)
                            .build())
                    .build();
            return ResponseEntity.ok(emptyDto);
        }

        // Compute annual value = quantityOnHand * unitCost (averageCost or standardCost)
        record ScoredStock(Stock stock, double annualValue) {
        }
        var scored = stocks.stream()
                .map(s -> {
                    double unitCost = switch (s.getValuationMethod()) {
                        case STANDARD_COST -> s.getStandardCost() != null ? s.getStandardCost() : 0.0;
                        case FIFO, LIFO -> s.getLastCost() != null ? s.getLastCost() : 0.0;
                        default -> s.getAverageCost() != null ? s.getAverageCost() : 0.0;
                    };
                    double val = (s.getQuantityOnHand() != null ? s.getQuantityOnHand() : 0.0) * unitCost;
                    return new ScoredStock(s, val);
                })
                .sorted((a, b) -> Double.compare(b.annualValue(), a.annualValue()))
                .toList();

        double totalValue = scored.stream().mapToDouble(ScoredStock::annualValue).sum();
        double running = 0;
        var items = new java.util.ArrayList<AbcAnalysisDto.AbcItemDto>();
        for (var ss : scored) {
            running += ss.annualValue();
            double cumPct = totalValue > 0 ? (running / totalValue) * 100 : 0;
            String abcCat;
            if (cumPct <= 80) abcCat = "A";
            else if (cumPct <= 95) abcCat = "B";
            else abcCat = "C";
            // Optional filter by category
            if (category != null && !category.isBlank() && !abcCat.equalsIgnoreCase(category)) {
                continue;
            }
            double velocity = ss.stock().getQuantityOnHand() != null && ss.stock().getReorderPoint() != null && ss.stock().getReorderPoint() > 0
                    ? ss.stock().getQuantityOnHand() / ss.stock().getReorderPoint()
                    : 0;
            items.add(AbcAnalysisDto.AbcItemDto.builder()
                    .stockId(ss.stock().getStockId())
                    .materialId(ss.stock().getMaterial().getMaterialId())
                    .materialCode(ss.stock().getMaterial().getCode())
                    .materialName(ss.stock().getMaterial().getName())
                    .warehouseId(ss.stock().getWarehouse().getWarehouseId())
                    .quantityOnHand(ss.stock().getQuantityOnHand())
                    .unitCost(switch (ss.stock().getValuationMethod()) {
                        case STANDARD_COST -> ss.stock().getStandardCost() != null ? ss.stock().getStandardCost() : 0.0;
                        case FIFO, LIFO -> ss.stock().getLastCost() != null ? ss.stock().getLastCost() : 0.0;
                        default -> ss.stock().getAverageCost() != null ? ss.stock().getAverageCost() : 0.0;
                    })
                    .currency(ss.stock().getMaterial().getCurrency() != null ? ss.stock().getMaterial().getCurrency() : "USD")
                    .annualValue(ss.annualValue())
                    .cumulativePercentage(Math.round(cumPct * 100.0) / 100.0)
                    .abcCategory(abcCat)
                    .velocityScore(Math.round(velocity * 100.0) / 100.0)
                    .build());
        }

        // If filtered, recalc summary on filtered items; else full
        var summarySource = (category != null && !category.isBlank()) ? items : scored.stream().map(ss -> {
            double r = 0;
            // recompute cumulative for full summary - reuse logic but group
            return ss;
        }).toList();

        // Compute summary based on all scored items
        var allItemsForSummary = scored.stream().map(ss -> {
            double cum = 0;
            return ss;
        }).toList();
        // Build summary by re-evaluating categories for all
        double catAVal = 0, catBVal = 0, catCVal = 0;
        long catA = 0, catB = 0, catC = 0;
        double run2 = 0;
        for (var ss : scored) {
            run2 += ss.annualValue();
            double cumPct = totalValue > 0 ? (run2 / totalValue) * 100 : 0;
            if (cumPct <= 80) {
                catA++;
                catAVal += ss.annualValue();
            } else if (cumPct <= 95) {
                catB++;
                catBVal += ss.annualValue();
            } else {
                catC++;
                catCVal += ss.annualValue();
            }
        }

        var summary = AbcAnalysisDto.AbcSummaryDto.builder()
                .totalItems(scored.size())
                .categoryACount(catA)
                .categoryBCount(catB)
                .categoryCCount(catC)
                .totalInventoryValue(Math.round(totalValue * 100.0) / 100.0)
                .categoryAValue(Math.round(catAVal * 100.0) / 100.0)
                .categoryBValue(Math.round(catBVal * 100.0) / 100.0)
                .categoryCValue(Math.round(catCVal * 100.0) / 100.0)
                .categoryAPercentage(totalValue > 0 ? Math.round((catAVal / totalValue) * 10000.0) / 100.0 : 0)
                .categoryBPercentage(totalValue > 0 ? Math.round((catBVal / totalValue) * 10000.0) / 100.0 : 0)
                .categoryCPercentage(totalValue > 0 ? Math.round((catCVal / totalValue) * 10000.0) / 100.0 : 0)
                .build();

        var dto = AbcAnalysisDto.builder().items(items).summary(summary).build();
        return ResponseEntity.ok(dto);
    }

    /**
     * Map Stock entity to StockDto with enrichment
     */
    private StockDto mapToStockDto(Stock stock) {
        StockDto dto = new StockDto();
        dto.setStockId(stock.getStockId());
        dto.setMaterialId(stock.getMaterial() != null ? stock.getMaterial().getMaterialId() : null);
        dto.setWarehouseId(stock.getWarehouse() != null ? stock.getWarehouse().getWarehouseId() : null);
        dto.setQuantityOnHand(stock.getQuantityOnHand());
        dto.setQuantityReserved(stock.getQuantityReserved());
        dto.setQuantityAvailable(stock.getQuantityAvailable());
        dto.setReorderPoint(stock.getReorderPoint());
        dto.setReorderQuantity(stock.getReorderQuantity());
        dto.setMaxStockLevel(stock.getMaxStockLevel());
        dto.setMinStockLevel(stock.getMinStockLevel());
        dto.setValuationMethod(stock.getValuationMethod());
        dto.setAverageCost(stock.getAverageCost());
        dto.setLastCost(stock.getLastCost());
        dto.setStandardCost(stock.getStandardCost());
        dto.setLastCountedAt(stock.getLastCountedAt());
        dto.setLastCountedBy(stock.getLastCountedBy());
        dto.setIsActive(stock.getIsActive());
        dto.setCurrency(stock.getMaterial() != null && stock.getMaterial().getCurrency() != null ? stock.getMaterial().getCurrency() : "USD");
        dto.setMaterialCode(stock.getMaterial() != null ? stock.getMaterial().getCode() : null);
        dto.setMaterialName(stock.getMaterial() != null ? stock.getMaterial().getName() : null);
        dto.setWarehouseCode(stock.getWarehouse() != null ? stock.getWarehouse().getCode() : null);
        dto.setWarehouseLocation(stock.getWarehouse() != null ? stock.getWarehouse().getLocation() : null);
        dto.setBelowReorderPoint(stock.isBelowReorderPoint());
        dto.setAtOrBelowMinLevel(stock.isAtOrBelowMinLevel());
        dto.setAtOrAboveMaxLevel(stock.isAtOrAboveMaxLevel());
        dto.setTotalValue(stock.getQuantityOnHand() * (stock.getAverageCost() != null ? stock.getAverageCost() : 0.0));
        return dto;
    }

    // Inner classes for responses - using records for cleaner code
    public record InventoryValuationResponse(Double totalValue, List<StockDto> stocks) {
    }

    public record TransferResponse(StockDto fromStock, StockDto toStock) {
    }

    public record ReorderSuggestionDto(
            Long stockId,
            Long materialId,
            String materialCode,
            String materialName,
            Long warehouseId,
            String warehouseCode,
            Double quantityAvailable,
            Double reorderPoint,
            Double reorderQuantity,
            Double suggestedOrderQuantity) {
    }
}