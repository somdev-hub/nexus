package com.nexus.core.service.interfaces;

import com.nexus.core.payload.ProductDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface ProductService {

    public ResponseEntity<?> addProduct(ProductDto product);

    public ResponseEntity<?> getProductById(Long id);

    public ResponseEntity<?> getProductByIdAndOrg(Long id, Long orgId);

    public ResponseEntity<?> getAllProductsByOrgId(Long orgId, Pageable pageable);

    public ResponseEntity<?> updateProductByIdAndOrg(Long id, Long orgId, ProductDto product);

    public ResponseEntity<?> deleteProductByIdAndOrg(Long id, Long orgId);
}
