package com.nexus.core.controller;

import com.nexus.core.annotation.LogActivity;
import com.nexus.core.exception.InvalidCredentialsException;
import com.nexus.core.payload.ProductDto;
import com.nexus.core.service.interfaces.ProductService;
import com.nexus.core.utils.CommonUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/core/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CommonUtils commonUtils;

    @PostMapping("/add")
    @LogActivity("Add Product")
    public ResponseEntity<?> addProduct(@Valid @RequestBody ProductDto product,
                                        @RequestHeader("Authorization") String token) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        // Get organization ID from request context (set by OrganizationContextFilter)
        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        // Set organization ID on the product DTO
        product.setOrg(orgId);

        return productService.addProduct(product);
    }

    @GetMapping("/{id}")
    @LogActivity("Get Product")
    public ResponseEntity<?> getProduct(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        // Get organization ID from request context
        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        return productService.getProductByIdAndOrg(id, orgId);
    }

    @GetMapping("/all")
    @LogActivity("Get All Products")
    public ResponseEntity<?> getAllProducts(@RequestHeader("Authorization") String token,
                                            @PageableDefault(size = 20) Pageable pageable) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        // Get organization ID from request context
        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        return productService.getAllProductsByOrgId(orgId, pageable);
    }

    /**
     * Extract organization ID from request attributes set by
     * OrganizationContextFilter.
     * This uses the request context holder pattern.
     */
    private Long getOrganizationIdFromContext() {
        return com.nexus.core.security.OrganizationContextHolder.getCurrentOrganizationId();
    }

    @PutMapping("/{id}")
    @LogActivity("Update Product")
    public ResponseEntity<?> updateProduct(@PathVariable Long id,
                                           @RequestBody ProductDto product,
                                           @RequestHeader("Authorization") String token) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        product.setOrg(orgId);

        return productService.updateProductByIdAndOrg(id, orgId, product);
    }

    @DeleteMapping("/{id}")
    @LogActivity("Delete Product")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id,
                                           @RequestHeader("Authorization") String token) {
        if (!commonUtils.validateToken(token)) {
            throw new InvalidCredentialsException();
        }

        Long orgId = getOrganizationIdFromContext();
        if (orgId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization context not found");
        }

        return productService.deleteProductByIdAndOrg(id, orgId);
    }

}
