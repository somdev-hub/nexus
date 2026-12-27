package com.nexus.core.controller;

import com.nexus.core.annotation.LogActivity;
import com.nexus.core.payload.StockDto;
import com.nexus.core.service.interfaces.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for Stock operations.
 * Supports FR-RET-010: Multi-Warehouse Inventory
 * Supports FR-RET-011: Reorder Point Automation
 * Supports FR-RET-014: Inventory Valuation
 */
@RestController
@RequestMapping("/core/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @PostMapping("/add")
    @LogActivity("Create Stock")
    public ResponseEntity<?> addStock(@Valid @RequestBody StockDto stockDto) {
        return stockService.addStock(stockDto);
    }

    @GetMapping("/{id}")
    @LogActivity("Get Stock")
    public ResponseEntity<?> getStock(@PathVariable Long id) {
        return stockService.getStockById(id);
    }

    @GetMapping("/material/{materialId}/warehouse/{warehouseId}")
    @LogActivity("Get Stock by Material and Warehouse")
    public ResponseEntity<?> getStockByMaterialAndWarehouse(@PathVariable Long materialId,
                                                            @PathVariable Long warehouseId) {
        return stockService.getStockByMaterialAndWarehouse(materialId, warehouseId);
    }

    @GetMapping("/all")
    @LogActivity("Get All Stocks")
    public ResponseEntity<?> getAllStocks(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) Boolean belowReorderPoint,
            @RequestParam(required = false) Boolean atOrBelowMinLevel,
            @PageableDefault(size = 20) Pageable pageable) {
        return stockService.getAllStockByOrgId(warehouseId, materialId, belowReorderPoint, atOrBelowMinLevel, pageable);
    }

    @GetMapping("/valuation")
    @LogActivity("Get Inventory Valuation")
    public ResponseEntity<?> getInventoryValuation(
            @RequestParam(required = false) Long warehouseId) {
        if (warehouseId != null) {
            return stockService.getWarehouseInventoryValuation(warehouseId);
        }
        return stockService.getInventoryValuation();
    }

    @PostMapping("/{stockId}/adjust")
    @LogActivity("Adjust Stock")
    public ResponseEntity<?> adjustStock(@PathVariable Long stockId, @RequestParam Double quantity,
                                         @RequestParam String reason, @RequestParam String referenceType, @RequestParam Long referenceId) {
        return stockService.adjustStock(stockId, quantity, reason, referenceType, referenceId);
    }

    @PostMapping("/{stockId}/reserve")
    @LogActivity("Reserve Stock")
    public ResponseEntity<?> reserveStock(@PathVariable Long stockId, @RequestParam Double quantity,
                                          @RequestParam String referenceType, @RequestParam Long referenceId) {
        return stockService.reserveStock(stockId, quantity, referenceType, referenceId);
    }

    @PostMapping("/{stockId}/release-reservation")
    @LogActivity("Release Stock Reservation")
    public ResponseEntity<?> releaseReservation(@PathVariable Long stockId, @RequestParam Double quantity,
                                                @RequestParam String referenceType, @RequestParam Long referenceId) {
        return stockService.releaseReservation(stockId, quantity, referenceType, referenceId);
    }

    @PostMapping("/{fromStockId}/transfer")
    @LogActivity("Transfer Stock")
    public ResponseEntity<?> transferStock(@PathVariable Long fromStockId, @RequestParam Long toWarehouseId,
                                           @RequestParam Double quantity, @RequestParam String reason) {
        return stockService.transferStock(fromStockId, toWarehouseId, quantity, reason);
    }

    @PostMapping("/{stockId}/cycle-count")
    @LogActivity("Record Cycle Count")
    public ResponseEntity<?> recordCycleCount(@PathVariable Long stockId, @RequestParam Double countedQuantity,
                                              @RequestParam String countedBy) {
        return stockService.recordCycleCount(stockId, countedQuantity, countedBy);
    }

    @GetMapping("/reorder-suggestions")
    @LogActivity("Get Reorder Suggestions")
    public ResponseEntity<?> getReorderSuggestions(@PageableDefault(size = 20) Pageable pageable) {
        return stockService.getReorderSuggestions(pageable);
    }

    @PutMapping("/{stockId}/settings")
    @LogActivity("Update Stock Settings")
    public ResponseEntity<?> updateStockSettings(@PathVariable Long stockId,
                                                 @RequestParam(required = false) Double reorderPoint,
                                                 @RequestParam(required = false) Double reorderQuantity,
                                                 @RequestParam(required = false) Double minStockLevel,
                                                 @RequestParam(required = false) Double maxStockLevel) {
        return stockService.updateStockSettings(stockId, reorderPoint, reorderQuantity, minStockLevel, maxStockLevel);
    }

    @GetMapping("/abc-analysis")
    @LogActivity("Get ABC Analysis")
    public ResponseEntity<?> getAbcAnalysis(@RequestParam(required = false) String category) {
        return stockService.getAbcAnalysis(category);
    }
}