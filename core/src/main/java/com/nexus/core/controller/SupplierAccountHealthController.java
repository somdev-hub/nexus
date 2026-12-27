package com.nexus.core.controller;

import com.nexus.core.annotation.LogActivity;
import com.nexus.core.service.interfaces.SupplierAccountHealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/core/supplier/account-health")
@RequiredArgsConstructor
public class SupplierAccountHealthController {

    private final SupplierAccountHealthService healthService;

    @GetMapping("/{buyerOrgId}")
    @LogActivity("Get Account Health")
    public ResponseEntity<?> getAccountHealth(@PathVariable Long buyerOrgId) {
        return healthService.getAccountHealth(buyerOrgId);
    }

    @GetMapping("/all")
    @LogActivity("Get All Account Health")
    public ResponseEntity<?> getAllHealth() {
        return healthService.getAllAccountHealths();
    }

    @GetMapping("/summary")
    @LogActivity("Get Account Health Summary")
    public ResponseEntity<?> getSummary() {
        return healthService.getHealthSummary();
    }
}
