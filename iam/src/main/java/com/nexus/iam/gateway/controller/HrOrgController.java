package com.nexus.iam.gateway.controller;

import com.nexus.iam.gateway.service.interfaces.HrOrgService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iam/hr/orgs")
@CrossOrigin(origins = "*", allowedHeaders = "*")
@RequiredArgsConstructor
public class HrOrgController {

    private final HrOrgService hrOrgService;

    @PostMapping("/{orgId}/account-info")
    public ResponseEntity<?> createAccountInfo(
            @PathVariable Long orgId,
            @RequestBody String dto,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.createOrgAccountInfo(orgId, dto, auth);
    }

    @GetMapping("/{orgId}/account-info")
    public ResponseEntity<?> getAccountInfo(
            @PathVariable Long orgId, @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.getOrgAccountInfo(orgId, auth);
    }

    @PutMapping("/{orgId}/account-info")
    public ResponseEntity<?> updateAccountInfo(
            @PathVariable Long orgId,
            @RequestBody String dto,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.updateOrgAccountInfo(orgId, dto, auth);
    }

    @DeleteMapping("/{orgId}/account-info")
    public ResponseEntity<?> deleteAccountInfo(
            @PathVariable Long orgId, @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.deleteOrgAccountInfo(orgId, auth);
    }

    @PostMapping("/{orgId}/addresses")
    public ResponseEntity<?> createAddress(
            @PathVariable Long orgId,
            @RequestBody String dto,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.createOrgAddress(orgId, dto, auth);
    }

    @GetMapping("/{orgId}/addresses")
    public ResponseEntity<?> getAddresses(
            @PathVariable Long orgId, @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.getOrgAddresses(orgId, auth);
    }

    @GetMapping("/{orgId}/addresses/{addressId}")
    public ResponseEntity<?> getAddress(
            @PathVariable Long orgId,
            @PathVariable Long addressId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.getOrgAddress(orgId, addressId, auth);
    }

    @PutMapping("/{orgId}/addresses/{addressId}")
    public ResponseEntity<?> updateAddress(
            @PathVariable Long orgId,
            @PathVariable Long addressId,
            @RequestBody String dto,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.updateOrgAddress(orgId, addressId, dto, auth);
    }

    @DeleteMapping("/{orgId}/addresses/{addressId}")
    public ResponseEntity<?> deleteAddress(
            @PathVariable Long orgId,
            @PathVariable Long addressId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return hrOrgService.deleteOrgAddress(orgId, addressId, auth);
    }
}
