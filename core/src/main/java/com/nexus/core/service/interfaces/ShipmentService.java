package com.nexus.core.service.interfaces;

import com.nexus.core.dto.ShipmentDocumentDto;
import com.nexus.core.dto.ShipmentDto;
import com.nexus.core.dto.ShipmentStopDto;
import com.nexus.core.dto.TrackingEventDto;
import com.nexus.core.model.enums.ShipmentMode;
import com.nexus.core.model.enums.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ShipmentService {

    // Shipment CRUD operations
    ShipmentDto createShipment(ShipmentDto shipmentDto);

    Optional<ShipmentDto> getShipmentById(Long shipmentId);

    Page<ShipmentDto> getAllShipments(Pageable pageable);

    Page<ShipmentDto> getShipmentsByStatus(ShipmentStatus status, Pageable pageable);

    Page<ShipmentDto> getShipmentsByMode(ShipmentMode mode, Pageable pageable);

    // Filter shipments by reference type (e.g. CONSIGNMENT_FILL, VMI_REPLENISHMENT).
    Page<ShipmentDto> getShipmentsByReferenceType(List<String> referenceTypes, Pageable pageable);

    Page<ShipmentDto> getShipmentsByDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate,
                                              Pageable pageable);

    Page<ShipmentDto> getShipmentsBySupplier(Long supplierId, Pageable pageable);

    // Supplier-org scoped list (consignment-fill / VMI / PO shipments).
    Page<ShipmentDto> getShipmentsBySupplierOrg(Long orgId, Pageable pageable);

    // Supplier-owned core shipments only (consignment-fill / VMI).
    Page<ShipmentDto> getSupplierCoreShipments(Long orgId, Pageable pageable);

    Page<ShipmentDto> getRetailerShipments(Long orgId, ShipmentStatus status,
                                           String referenceType, String search, Pageable pageable);

    Page<ShipmentDto> getRetailerCoreShipments(Long orgId, Pageable pageable);

    Page<ShipmentDto> getRetailerPurchaseOrderShipments(Long orgId, Pageable pageable);

    Optional<ShipmentDto> getRetailerShipmentById(Long shipmentId, Long orgId);

    List<TrackingEventDto> getRetailerTrackingEvents(Long shipmentId, Long orgId);

    Page<ShipmentDto> getShipmentsByWarehouse(Long warehouseId, Pageable pageable);

    // Load-board: shipments booked to the calling logistics org (org from request context).
    Page<ShipmentDto> getShipmentsByLogisticsOrg(Pageable pageable);

    ShipmentDto updateShipment(Long shipmentId, ShipmentDto shipmentDto);

    void deleteShipment(Long shipmentId);

    // Shipment status transitions
    // Consolidated status transition
    ShipmentDto transitionShipmentStatus(Long shipmentId, ShipmentStatus newStatus, Map<String, Object> params);

    // Shipment stops management
    ShipmentStopDto addStopToShipment(Long shipmentId, ShipmentStopDto stopDto);

    ShipmentStopDto updateStop(Long stopId, ShipmentStopDto stopDto);

    void removeStop(Long stopId);

    List<ShipmentStopDto> getStopsByShipment(Long shipmentId);

    // Consolidated stop status transition
    ShipmentStopDto transitionStopStatus(Long stopId, com.nexus.core.model.enums.StopStatus newStatus,
                                         Map<String, Object> params);

    // Tracking events
    TrackingEventDto addTrackingEvent(Long shipmentId, TrackingEventDto eventDto);

    List<TrackingEventDto> getTrackingEventsByShipment(Long shipmentId);

    TrackingEventDto getLatestTrackingEvent(Long shipmentId);

    // Documents
    ShipmentDocumentDto addDocument(Long shipmentId, ShipmentDocumentDto documentDto);

    List<ShipmentDocumentDto> getDocumentsByShipment(Long shipmentId);

    List<ShipmentDocumentDto> getDocumentsByShipmentAndType(Long shipmentId,
                                                            com.nexus.core.model.enums.ShipmentDocumentType documentType);

    void deleteDocument(Long documentId);

    // Freight cost management (Consolidated)
    ShipmentDto updateFreightCost(Long shipmentId, java.math.BigDecimal estimatedCost, java.math.BigDecimal actualCost,
                                  java.util.Currency currency);

    // Search and filtering
    Page<ShipmentDto> searchShipments(String query, Pageable pageable);

    List<ShipmentDto> getShipmentsRequiringAttention();

    List<ShipmentDto> getOverdueShipments();

    List<Long> getReviewedShipmentIds();

    org.springframework.data.domain.Page<com.nexus.core.dto.ShipmentReviewDto> getShipmentReviews(org.springframework.data.domain.Pageable pageable);

    java.util.List<com.nexus.core.dto.SupplierReviewSummary> getSupplierReviewSummaries();

    // Retailer review of a delivered shipment (drives performance + risk)
    Map<String, Object> reviewDeliveredShipment(Long shipmentId, Map<String, Object> review);
}