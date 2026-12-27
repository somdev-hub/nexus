package com.nexus.core.repository;

import com.nexus.core.model.entities.InvoiceLineItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceLineItemRepo extends JpaRepository<InvoiceLineItem, Long> {
}