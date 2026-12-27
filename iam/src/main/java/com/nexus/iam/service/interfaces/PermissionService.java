package com.nexus.iam.service.interfaces;

import com.nexus.iam.dto.GrantPermissionDto;
import org.springframework.http.ResponseEntity;

public interface PermissionService {
    ResponseEntity<?> grantPermission(GrantPermissionDto grantPermissionDto);

    ResponseEntity<?> revokePermission(Long permissionId);

    ResponseEntity<?> hasPermission(GrantPermissionDto grantPermissionDto);

    ResponseEntity<?> roleHasPermission(GrantPermissionDto grantPermissionDto);

    ResponseEntity<?> getAllowedActions(Long userId, String resourceName);
}
