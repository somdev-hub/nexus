package com.nexus.iam.controller;

import com.nexus.iam.annotation.LogActivity;
import com.nexus.iam.service.interfaces.DriverOnboardingService;
import com.nexus.iam.utils.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Driver Onboarding Controller
 *
 * <p>Handles IAM-side driver onboarding endpoints: creates the IAM user (DRIVER role, one-time
 * password), HR employee record, and links to the Core logistics driver record.
 */
@Slf4j
@RestController
@RequestMapping("/iam/core/logistics")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class DriverOnboardingController {

    private final DriverOnboardingService onboardingService;

    @LogActivity("Onboard Driver as Employee via IAM")
    @PostMapping("/fleet/drivers/onboard")
    public ResponseEntity<?> onboardDriver(
            @RequestBody Map<String, Object> body,
            @RequestHeader("Authorization") String auth,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org) {
        return onboardingService.onboardDriver(body, auth, org);
    }

    @LogActivity("Sync Onboarded Driver Details via IAM")
    @PutMapping("/fleet/drivers/{id}/onboard-sync")
    public ResponseEntity<?> syncDriverOnboard(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body,
            @RequestHeader("Authorization") String auth,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org) {
        return onboardingService.syncDriverOnboard(id, body, auth, org);
    }

    @LogActivity("Get Driver Onboard Details via IAM")
    @GetMapping("/fleet/drivers/{id}/onboard-details")
    public ResponseEntity<?> getDriverOnboardDetails(
            @PathVariable Long id,
            @RequestHeader("Authorization") String auth,
            @RequestHeader(CommonConstants.X_ORGANIZATION_ID) String org) {
        return onboardingService.getDriverOnboardDetails(id, auth, org);
    }
}
