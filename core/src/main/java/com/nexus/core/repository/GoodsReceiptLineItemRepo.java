package com.nexus.core.repository;

import com.nexus.core.model.entities.GoodsReceiptLineItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GoodsReceiptLineItemRepo extends JpaRepository<GoodsReceiptLineItem, Long> {

    Optional<GoodsReceiptLineItem> findByPoLineItemLineItemId(Long lineItemId);

}