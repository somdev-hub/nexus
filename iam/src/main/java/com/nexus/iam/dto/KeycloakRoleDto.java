package com.nexus.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO for Keycloak Role representation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeycloakRoleDto {
    private String id; // Keycloak UUID
    private String name;
    private String description;
    private boolean composite;
    private Set<String> attributes;
}
