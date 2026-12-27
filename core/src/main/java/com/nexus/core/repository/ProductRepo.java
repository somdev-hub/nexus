package com.nexus.core.repository;

import com.nexus.core.model.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepo extends JpaRepository<Product, Long> {

    Optional<Product> findByProductId(Long productId);

    Page<Product> findByOrg(Long orgId, Pageable pageable);

    Optional<Product> findByProductIdAndOrg(Long productId, Long orgId);

}
