package com.nexus.iam.service.interfaces;

import org.springframework.http.ResponseEntity;

import java.util.Map;

/**
 * Driver Onboarding Service Interface
 *
 * <p>Handles IAM-side driver onboarding: creates the IAM user (DRIVER role, generated one-time
 * password in Keycloak), creates the HR employee record, and links both to the Core logistics
 * driver record.
 */
public interface DriverOnboardingService {

    /**
     * Onboards a driver as an employee, mirroring the HR app's add-employee flow: creates the IAM
     * user (DRIVER role, generated one-time password), then the HR employee record (compensation +
     * bank records), then the core driver record linked to both.
     */
    ResponseEntity<?> onboardDriver(Map<String, Object> body, String auth, String org);

    /**
     * Edits an already-created driver. When the driver has no IAM link yet and the request carries
     * the employee details, the missing IAM user and HR record are created first; otherwise profile
     * changes are synced into the linked IAM user. Always updates the core driver record.
     */
    ResponseEntity<?> syncDriverOnboard(Long id, Map<String, Object> body, String auth, String org);

    /**
     * Full employee view of a driver for the edit dialog: the core driver record, its linked IAM user
     * profile, and — when present — the HR department and bank records.
     */
    ResponseEntity<?> getDriverOnboardDetails(Long id, String auth, String org);
}
