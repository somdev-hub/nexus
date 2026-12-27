package com.nexus.core.service.interfaces;

import com.nexus.core.payload.GoodsReceiptDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface GoodsReceiptService {

    ResponseEntity<?> createGoodsReceipt(GoodsReceiptDto grDto);

    ResponseEntity<?> getGoodsReceiptById(Long id);

    ResponseEntity<?> getAllGoodsReceipts(String status, Long purchaseOrderId, Long supplierId,
                                          Long shipmentId, Pageable pageable);

    ResponseEntity<?> getSourceContext(Long shipmentId);

    ResponseEntity<?> updateGoodsReceipt(Long id, GoodsReceiptDto grDto);

    ResponseEntity<?> transitionStatus(Long id, com.nexus.core.model.enums.GoodsReceiptStatus newStatus,
                                       Map<String, Object> params);
}