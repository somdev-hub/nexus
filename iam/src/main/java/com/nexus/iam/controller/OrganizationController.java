package com.nexus.iam.controller;

import com.nexus.iam.annotation.LogActivity;
import com.nexus.iam.dto.OrganizationDto;
import com.nexus.iam.entities.OrgType;
import com.nexus.iam.entities.Organization;
import com.nexus.iam.entities.User;
import com.nexus.iam.repository.UserRepository;
import com.nexus.iam.security.AuthenticationUtil;
import com.nexus.iam.service.interfaces.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/iam/organizations")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    private final UserRepository userRepository;

    private final AuthenticationUtil keycloakTokenUtil;

    @LogActivity("Create Organization")
    @PostMapping("/add")
    public ResponseEntity<?> createOrganization(
            @RequestBody OrganizationDto organizationDto, @RequestParam Long member) {

        if (ObjectUtils.isEmpty(member)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Member ID is required");
        }
        if (ObjectUtils.isEmpty(organizationDto) || ObjectUtils.isEmpty(organizationDto.getOrgName())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization data is required");
        }

        // Create the organization
        OrganizationDto organization = organizationService.createOrganization(organizationDto, member);

        // Fetch the updated user to get role and organization information
        User updatedUser = userRepository.findById(member).orElse(null);

        // Build comprehensive response
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("organization", organization);
        responseBody.put("orgId", organization.getId());

        // Get the first role from user's roles
        if (updatedUser != null && !updatedUser.getRoles().isEmpty()) {
            String role =
                    updatedUser.getRoles().stream()
                            .findFirst()
                            .map(r -> "ROLE_" + r.getName())
                            .orElse("ROLE_USER");
            responseBody.put("role", role);
        } else {
            responseBody.put("role", "ROLE_DIRECTOR");
        }

        responseBody.put("message", "Organization created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
    }

    @LogActivity("Get Organization By ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrganizationById(@PathVariable Long id) {
        if (ObjectUtils.isEmpty(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization ID is required");
        }
        return ResponseEntity.ok(organizationService.getOrganizationById(id));
    }

    @LogActivity("Get Organization Details")
    @GetMapping("/details/{id}")
    public ResponseEntity<?> getOrganizationDetails(@PathVariable Long id) {
        if (ObjectUtils.isEmpty(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Organization ID is required");
        }
        return organizationService.getOrganizationDetailsById(id);
    }

    @LogActivity("Get All Organizations")
    @GetMapping("/")
    public ResponseEntity<?> getAllOrganizations() {
        List<Organization> organizations = organizationService.getAllOrganizations();
        return ResponseEntity.ok(organizations);
    }

    @LogActivity("Get Organization Directory")
    @GetMapping("/directory")
    public ResponseEntity<?> getOrganizationDirectory(
            @RequestParam String orgType, @RequestParam(required = false) String search) {
        if (ObjectUtils.isEmpty(orgType)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("orgType is required (RETAILER, SUPPLIER, LOGISTICS)");
        }
        final OrgType type;
        try {
            type = OrgType.valueOf(orgType.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid orgType: " + orgType + " (RETAILER, SUPPLIER, LOGISTICS)");
        }
        return ResponseEntity.ok(organizationService.getOrganizationDirectory(type, search));
    }

    @LogActivity("Get Organization By Name")
    @GetMapping("/name/{orgName}")
    public ResponseEntity<?> getOrganizationByName(@PathVariable String orgName) {
        OrganizationDto organization = organizationService.getOrganizationByName(orgName);
        return ResponseEntity.ok(organization);
    }

    @LogActivity("Update Organization")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrganization(
            @PathVariable Long id, @RequestBody OrganizationDto organizationDto) {
        OrganizationDto organization = organizationService.updateOrganization(id, organizationDto);
        return ResponseEntity.ok(organization);
    }

    @LogActivity("Delete Organization")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrganization(@PathVariable Long id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @LogActivity("Get User Organization Details")
    @GetMapping(value = "/user-org/details")
    public ResponseEntity<?> getUserOrganizationDetails(@RequestParam Long userId) {
        Map<String, Object> userOrgDetails = organizationService.getUserOrganizationDetails(userId);
        return ResponseEntity.ok(userOrgDetails);
    }

    @LogActivity("Get Employee Insights")
    @GetMapping("/employees/insights")
    public ResponseEntity<?> getEmployeeInsights(@RequestParam Long orgId) {
        return organizationService.getEmployeeInsights(orgId);
    }

    @LogActivity("Get Employee Directory")
    @GetMapping("/employee/directory")
    public ResponseEntity<?> getEmployeeDirectory(
            @RequestParam Long orgId,
            @RequestParam(value = "pageNo", required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(value = "pageOffset", required = false, defaultValue = "10")
            Integer pageOffset) {
        return organizationService.getEmployeeDirectory(orgId, pageNo, pageOffset);
    }

    @LogActivity("Get Employee Details")
    @GetMapping("/employee/details")
    public ResponseEntity<?> getEmployeeDetails(@RequestParam Long userId) {
        return organizationService.getEmployeeDetails(userId);
    }

    @LogActivity("Get Employees Attendance")
    @GetMapping("/employees/attendance")
    public ResponseEntity<?> getEmployeesAttendance(
            @RequestParam Long orgId,
            @RequestParam(required = false) Long deptId,
            @RequestParam String date,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestHeader("Authorization") String authHeader) {
        if (ObjectUtils.isEmpty(authHeader) || !keycloakTokenUtil.validateToken(authHeader)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getEmployeesAttendance(
                orgId, deptId, date, pageNo, pageOffset, authHeader);
    }

    @LogActivity("Toggle Attendance")
    @GetMapping("/employee/toggle-attendance")
    public ResponseEntity<?> toggleAttendance(
            @RequestParam Long userId, @RequestHeader("Authorization") String authHeader) {
        if (ObjectUtils.isEmpty(authHeader) || !keycloakTokenUtil.validateToken(authHeader)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.toggleAttendance(userId, authHeader);
    }

    @LogActivity("Get Payroll Employees")
    @GetMapping("/get-payroll-employees")
    public ResponseEntity<?> getPayrollEmployees(
            @RequestParam Long orgId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String role,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageOffset,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getPayrollEmployees(orgId, deptId, role, pageNo, pageOffset, token);
    }

    @LogActivity("Get Employee This Month Attendance")
    @GetMapping("/get-employee-this-month-attendance/{id}")
    public ResponseEntity<?> getEmployeeThisMonthAttendance(
            @PathVariable Long id, @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getEmployeeThisMonthAttendance(id, token);
    }

    @LogActivity("Get Processed Payrolls")
    @GetMapping("/get-processed-payrolls")
    public ResponseEntity<?> getProcessedPayrolls(
            @RequestParam Long orgId,
            @RequestParam Integer month,
            @RequestParam Integer year,
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getProcessedPayrolls(orgId, month, year, pageNo, pageSize, token);
    }

    @LogActivity("Get Payroll Graphs")
    @GetMapping("/get-payroll-graphs")
    public ResponseEntity<?> getPayrollGraphs(
            @RequestParam Long orgId,
            @RequestParam String month,
            @RequestParam Integer year,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getPayrollGraphs(orgId, month, year);
    }

    @LogActivity("Get Payroll Insights")
    @GetMapping("/get-payroll-insights")
    public ResponseEntity<?> getPayrollInsights(
            @RequestParam Long orgId,
            @RequestParam String month,
            @RequestParam Integer year,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getPayrollInsights(orgId, month, year);
    }

    @LogActivity("Create Hr Request")
    @PostMapping("/hr-request")
    public ResponseEntity<?> createHrRequest(
            @RequestBody String requestBody, @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.createHrRequest(requestBody, token);
    }

    @LogActivity("Get Many Hr Requests")
    @GetMapping("/hr-requests")
    public ResponseEntity<?> getManyHrRequests(
            @RequestParam Long orgId,
            @RequestParam(required = false) String requestType,
            @RequestParam(required = false) String status,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "offset", required = false, defaultValue = "10") Integer offset,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getManyHrRequests(orgId, requestType, status, page, offset, token);
    }

    @LogActivity("Take Action on Hr Request")
    @PostMapping("/hr-request/action")
    public ResponseEntity<?> takeActionOnHrRequest(
            @RequestParam Long requestId,
            @RequestParam String action,
            @RequestParam String resolutionRemarks,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.takeActionOnHrRequest(requestId, action, resolutionRemarks, token);
    }

    @LogActivity("Get Closed Hr Requests")
    @GetMapping("/hr-requests/closed")
    public ResponseEntity<?> getClosedHrRequests(
            @RequestParam Long orgId,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "offset", required = false, defaultValue = "10") Integer offset,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.getClosedHrRequests(orgId, page, offset, token);
    }

    @LogActivity("Get Hr Requests Insights")
    @GetMapping("hr-requests/insights")
    public ResponseEntity<?> getHrRequestsInsights(@RequestParam Long orgId) {
        return organizationService.getHrRequestInsights(orgId);
    }

    @LogActivity("Get Time Management Quick Update")
    @GetMapping("/time-management/quick-update")
    public ResponseEntity<?> getTimeManagementQuickUpdate(@RequestParam Long empId) {
        return organizationService.getTimeManagementQuickUpdate(empId);
    }

    @LogActivity("Get Hero Analytics")
    @GetMapping("/hero-analytics")
    public ResponseEntity<?> getHeroAnalytics(@RequestParam Long orgId) {
        return organizationService.getHeroAnalytics(orgId);
    }

    @LogActivity("Get Today Hr Requests")
    @GetMapping("/hr-requests/today")
    public ResponseEntity<?> getTodayHrRequests(
            @RequestParam Long orgId,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer offset,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String empName) {
        return organizationService.getTodayAppliedHrRequests(orgId, status, page, offset, empName);
    }

    @LogActivity("Create Event Onboarding Template")
    @PostMapping("/event-onboarding/template")
    public ResponseEntity<?> createEventOnboardingTemplate(
            @RequestBody String requestBody, @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.createEventOnboardingTemplate(requestBody, token);
    }

    @LogActivity("Update Event Onboarding Template")
    @PutMapping("/event-onboarding/template")
    public ResponseEntity<?> updateEventOnboardingTemplate(
            @RequestBody String requestBody,
            @RequestParam(required = false) Boolean templateUpdate,
            @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.updateEventOnboardingTemplate(requestBody, templateUpdate, token);
    }

    @LogActivity("Add Event Onboarding Template Params")
    @PostMapping("/event-onboarding/template/params")
    public ResponseEntity<?> addEventOnboardingTemplateParams(
            @RequestBody String requestBody, @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.addEventOnboardingTemplateParams(requestBody, token);
    }

    @LogActivity("Update Event Onboarding Template Params")
    @PutMapping("/event-onboarding/template/params")
    public ResponseEntity<?> updateEventOnboardingTemplateParams(
            @RequestBody String requestBody, @RequestHeader("Authorization") String token) {
        if (ObjectUtils.isEmpty(token) || !keycloakTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");
        }
        return organizationService.updateEventOnboardingTemplateParams(requestBody, token);
    }

    @LogActivity("Get Event Onboarding Templates")
    @GetMapping("/event-onboarding/template")
    public ResponseEntity<?> getEventOnboardingTemplates(@RequestParam Long orgId) {
        return organizationService.getEventOnboardingTemplates(orgId);
    }

    @LogActivity("Get Event Onboarding Template Details")
    @GetMapping("/event-onboarding/template/{eventTemplateId}")
    public ResponseEntity<?> getEventOnboardingTemplateDetails(@PathVariable Long eventTemplateId) {
        return organizationService.getEventOnboardingTemplateDetails(eventTemplateId);
    }

    @LogActivity("Get Event Onboarding Template Details by Name")
    @GetMapping("/event-onboarding/template/name")
    public ResponseEntity<?> getEventOnboardingTemplateDetailsByName(
            @RequestParam Long orgId, @RequestParam String templateName) {
        return organizationService.getEventOnboardingTemplateDetailsByName(orgId, templateName);
    }

    @LogActivity("Trigger Event Onboarding Mail")
    @PostMapping("/event-onboarding/trigger")
    public ResponseEntity<?> triggerEventOnboardingMail(@RequestBody String payload) {
        return organizationService.triggerEventOnboardingMail(payload);
    }

    @LogActivity("Get Event Onboarding Hits")
    @GetMapping("/event-onboarding/hits")
    public ResponseEntity<?> getEventOnboardingHits(
            @RequestParam String templateName, @RequestParam Long orgId) {
        return organizationService.getEventOnboardingHits(templateName, orgId);
    }

    @LogActivity("Get Event Status Breakdown")
    @GetMapping("/event-status-breakdown")
    public ResponseEntity<?> getEventStatusBreakdown(
            @RequestParam String templateName, @RequestParam Long orgId) {
        return organizationService.getEventStatusBreakdown(templateName, orgId);
    }
}
