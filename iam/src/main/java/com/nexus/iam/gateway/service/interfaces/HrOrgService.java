package com.nexus.iam.gateway.service.interfaces;

import org.springframework.http.ResponseEntity;

public interface HrOrgService {

    ResponseEntity<?> createOrgAccountInfo(Long orgId, String dto, String authToken);

    ResponseEntity<?> getOrgAccountInfo(Long orgId, String authToken);

    ResponseEntity<?> updateOrgAccountInfo(Long orgId, String dto, String authToken);

    ResponseEntity<?> deleteOrgAccountInfo(Long orgId, String authToken);

    ResponseEntity<?> createOrgAddress(Long orgId, String dto, String authToken);

    ResponseEntity<?> getOrgAddresses(Long orgId, String authToken);

    ResponseEntity<?> getOrgAddress(Long orgId, Long addressId, String authToken);

    ResponseEntity<?> updateOrgAddress(Long orgId, Long addressId, String dto, String authToken);

    ResponseEntity<?> deleteOrgAddress(Long orgId, Long addressId, String authToken);
}
