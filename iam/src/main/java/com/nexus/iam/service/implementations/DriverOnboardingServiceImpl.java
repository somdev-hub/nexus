package com.nexus.iam.service.implementations;

import com.nexus.iam.dto.KeycloakUserDto;
import com.nexus.iam.dto.LoginResponse;
import com.nexus.iam.entities.*;
import com.nexus.iam.properties.CoreWebConstants;
import com.nexus.iam.properties.HrWebConstants;
import com.nexus.iam.repository.DepartmentRepository;
import com.nexus.iam.repository.OrganizationRepository;
import com.nexus.iam.repository.RoleRepository;
import com.nexus.iam.repository.UserRepository;
import com.nexus.iam.service.interfaces.DriverOnboardingService;
import com.nexus.iam.service.interfaces.KeycloakAdminService;
import com.nexus.iam.service.interfaces.KeycloakAuthenticationService;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.*;

/**
 * Driver Onboarding Service Implementation
 *
 * <p>Handles IAM-side driver onboarding: creates the IAM user (DRIVER role, generated one-time
 * password in Keycloak), creates the HR employee record, and links both to the Core logistics
 * driver record.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DriverOnboardingServiceImpl implements DriverOnboardingService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final OrganizationRepository organizationRepository;

    private final DepartmentRepository departmentRepository;

    private final KeycloakAuthenticationService keycloakAuthenticationService;

    private final KeycloakAdminService keycloakAdminService;

    private final RestService restService;

    private final CommonUtils commonUtils;

    private final WebConstants webConstants;

    private final CoreWebConstants core;

    private final HrWebConstants hr;

    // ==================== Public API ====================

    @Override
    public ResponseEntity<?> onboardDriver(Map<String, Object> body, String auth, String org) {
        try {
            String email = objStr(body.get("email"));
            if (email == null || email.isBlank())
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Login email is required to onboard a driver as an employee"));
            if (Boolean.TRUE.equals(userRepository.existsByEmail(email)))
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "A user with this email already exists: " + email));

            CreatedEmployee created = createDriverEmployee(body, org);

            Map<String, Object> driverDto = driverDtoFrom(body);
            driverDto.put("iamUserId", created.user().getId());
            if (created.hrId() != null)
                driverDto.put("hrEmployeeId", String.valueOf(created.hrId()));

            ResponseEntity<?> coreResponse =
                    restService.iamRestCall(
                            core.getCoreLogisticsFleetDriversCreate(), driverDto, authHeaders(auth), HttpMethod.POST, null);
            if (!coreResponse.getStatusCode().is2xxSuccessful()) {
                // IAM user + HR record are already in place; surface everything for recovery
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("userId", created.user().getId());
                out.put("email", created.user().getEmail());
                out.put("password", created.password());
                if (created.hrId() != null) out.put("hrId", created.hrId());
                out.put(
                        "error",
                        "IAM user and HR record were created but the core driver record failed: "
                                + coreResponse.getBody());
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(out);
            }
            Map<String, Object> out = respToMap(coreResponse);
            if (out == null) out = new LinkedHashMap<>();
            out.put("password", created.password());
            if (created.hrId() != null) out.put("hrId", created.hrId());
            out.putAll(created.urls());
            out.put(
                    "message",
                    "Driver onboarded as an employee. Share the one-time password with them.");
            return ResponseEntity.status(HttpStatus.CREATED).body(out);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Driver onboarding failed: " + e.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> getDriverOnboardDetails(Long id, String auth, String org) {
        try {
            Map<String, Object> existing =
                    respToMap(
                            restService.iamRestCall(
                                    core.getCoreLogisticsFleetDriversById(),
                                    null,
                                    authHeaders(auth),
                                    HttpMethod.GET,
                                    id));
            if (existing == null)
                return ResponseEntity.badRequest().body(Map.of("error", "Driver not found"));
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("driver", existing);

            Long iamUserId = existing.get("iamUserId") instanceof Number n ? n.longValue() : null;
            if (iamUserId != null) {
                User user = userRepository.findById(iamUserId).orElse(null);
                if (user != null) {
                    Map<String, Object> iamUser = new LinkedHashMap<>();
                    iamUser.put("userId", user.getId());
                    iamUser.put("email", user.getEmail());
                    iamUser.put("name", user.getName());
                    iamUser.put("phone", user.getPhone());
                    iamUser.put("address", user.getAddress());
                    iamUser.put("personalEmail", user.getPersonalEmail());
                    iamUser.put(
                            "gender", user.getGender() != null ? user.getGender().name() : null);
                    iamUser.put("age", user.getAge());
                    iamUser.put(
                            "dateOfBirth",
                            user.getDateOfBirth() != null ? user.getDateOfBirth().toString() : null);
                    out.put("iamUser", iamUser);
                }
            }

            // HR record (department + bank records) — optional, ignore failures
            if (iamUserId != null) {
                try {
                    ResponseEntity<String> hrResponse =
                            restService.iamRestCall(
                                    UriComponentsBuilder.fromUriString(hr.getHrEmployeeDetails())
                                            .queryParam("empId", iamUserId)
                                            .toUriString(),
                                    null,
                                    authHeaders(auth),
                                    HttpMethod.GET,
                                    null);
                    if (hrResponse.getStatusCode().is2xxSuccessful()) {
                        Map<String, Object> hrBody = restService.parseJsonResponse(hrResponse.getBody());
                        if (hrBody != null) {
                            if (hrBody.get("department") != null)
                                out.put("department", String.valueOf(hrBody.get("department")));
                            if (hrBody.get("compensation") instanceof Map<?, ?> comp) {
                                Map<String, Object> compMap = new LinkedHashMap<>();
                                comp.forEach((k, v) -> compMap.put(String.valueOf(k), v));
                                if (compMap.get("bankRecords") != null)
                                    out.put("bankRecords", compMap.get("bankRecords"));
                            }
                        }
                    }
                } catch (Exception ex) {
                    // HR record missing or unreachable — return what we have
                }
            }
            return ResponseEntity.ok(out);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to load driver employee details: " + e.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> syncDriverOnboard(Long id, Map<String, Object> body, String auth, String org) {
        try {
            Map<String, Object> existing =
                    respToMap(
                            restService.iamRestCall(
                                    core.getCoreLogisticsFleetDriversById(),
                                    null,
                                    authHeaders(auth),
                                    HttpMethod.GET,
                                    id));
            if (existing == null)
                return ResponseEntity.badRequest().body(Map.of("error", "Driver not found"));
            Object existingIam = existing.get("iamUserId");
            Map<String, Object> driverDto = driverDtoFrom(body);
            Map<String, Object> out = new LinkedHashMap<>();

            Long linkedUserId =
                    existingIam instanceof Number n
                            ? n.longValue()
                            : existingIam != null && !String.valueOf(existingIam).isBlank()
                              ? Long.valueOf(String.valueOf(existingIam))
                              : null;

            if (linkedUserId != null) {
                // Already linked → sync profile changes into the IAM user
                User user = userRepository.findById(linkedUserId).orElse(null);
                if (user == null)
                    return ResponseEntity.badRequest()
                            .body(
                                    Map.of(
                                            "error",
                                            "Driver is linked to IAM user " + linkedUserId + " which no longer exists"));
                String newEmail = objStr(body.get("email"));
                if (newEmail != null
                        && !newEmail.isBlank()
                        && !newEmail.equalsIgnoreCase(user.getEmail())
                        && Boolean.TRUE.equals(userRepository.existsByEmail(newEmail)))
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("error", "A user with this email already exists: " + newEmail));
                applyProfile(user, body);
                userRepository.save(user);
                driverDto.put("iamUserId", user.getId());
                // keep the logistics defaults present even for existing orgs
                Role driverRole =
                        roleRepository.findByName("DRIVER").orElseGet(() -> {
                            Role r = new Role();
                            r.setName("DRIVER");
                            return roleRepository.save(r);
                        });
                ensureDriverDepartment(
                        user.getOrganization() != null
                                ? user.getOrganization()
                                : organizationRepository.findById(Long.valueOf(org)).orElse(null),
                        driverRole);
                out.put("message", "Driver details synced to IAM user and core record");
            } else {
                // Not linked → create the missing IAM user + HR record from the provided details
                String email = objStr(body.get("email"));
                if (email == null || email.isBlank())
                    return ResponseEntity.badRequest()
                            .body(
                                    Map.of(
                                            "error",
                                            "Email is required to create this driver's IAM user and HR record"));
                if (Boolean.TRUE.equals(userRepository.existsByEmail(email)))
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("error", "A user with this email already exists: " + email));
                CreatedEmployee created = createDriverEmployee(body, org);
                driverDto.put("iamUserId", created.user().getId());
                if (created.hrId() != null) driverDto.put("hrEmployeeId", String.valueOf(created.hrId()));
                out.put("password", created.password());
                if (created.hrId() != null) out.put("hrId", created.hrId());
                out.putAll(created.urls());
                out.put(
                        "message",
                        "Driver linked to a new IAM user and HR record. Share the one-time password.");
            }

            ResponseEntity<?> coreResponse =
                    restService.iamRestCall(
                            core.getCoreLogisticsFleetDriversByIdUpdate(),
                            driverDto,
                            authHeaders(auth),
                            HttpMethod.PUT,
                            id);
            if (!coreResponse.getStatusCode().is2xxSuccessful())
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body(
                                Map.of(
                                        "error",
                                        "IAM/HR update succeeded but the core driver update failed: "
                                                + coreResponse.getBody()));
            Map<String, Object> resp = respToMap(coreResponse);
            if (resp != null) out.putAll(resp);
            if (out.get("password") == null) out.remove("password");
            return ResponseEntity.ok(out);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Driver update failed: " + e.getMessage()));
        }
    }

    // ==================== Private helpers ====================

    /**
     * Result of creating an employee's IAM user + HR record during onboarding.
     */
    private record CreatedEmployee(User user, String password, Long hrId, Map<String, Object> urls) {
    }

    /**
     * Service-account headers for internal service-to-service calls.
     */
    private Map<String, String> authHeaders(String auth) {
        Map<String, String> headers = new HashMap<>();
        LoginResponse loginResponse =
                keycloakAuthenticationService
                        .login(webConstants.getGenericUserId(), webConstants.getGenericPassword())
                        .getBody();
        headers.put(HttpHeaders.AUTHORIZATION, "Bearer " + loginResponse.getAccessToken());
        headers.put(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        return headers;
    }

    /**
     * Shared half of onboarding: creates the IAM user with the DRIVER role and
     * a generated one-time password, then POSTs the HR employee-init payload
     * (compensation + bank records) exactly like the HR app's add-employee
     * flow does through IAM.
     */
    @SuppressWarnings("unchecked")
    private CreatedEmployee createDriverEmployee(Map<String, Object> body, String org) {
        User user = new User();
        user.setName(objStr(body.get("fullName")));
        user.setEmail(objStr(body.get("email")));
        user.setPhone(objStr(body.get("phone")));
        user.setAddress(objStr(body.get("address")));
        user.setPersonalEmail(objStr(body.get("personalEmail")));
        user.setGender(parseGender(objStr(body.get("gender"))));
        String age = objStr(body.get("age"));
        if (age != null && !age.isBlank()) user.setAge(Integer.valueOf(age));
        user.setDateOfBirth(parseIsoDate(objStr(body.get("dateOfBirth"))));
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        user.setOrganization(
                organizationRepository
                        .findById(Long.valueOf(org))
                        .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + org)));

        // DRIVER role + Operations department, created on the fly for orgs
        // that predate the logistics onboarding defaults
        Role driverRole =
                roleRepository.findByName("DRIVER").orElseGet(() -> {
                    Role r = new Role();
                    r.setName("DRIVER");
                    return roleRepository.save(r);
                });
        user.getRoles().add(driverRole);
        Department driverDept = ensureDriverDepartment(user.getOrganization(), driverRole);

        // Create user in Keycloak (password is managed by Keycloak, not stored locally)
        String driverPassword = generatedPassword();
        KeycloakUserDto keycloakUserDto =
                KeycloakUserDto.builder()
                        .username(user.getEmail())
                        .email(user.getEmail())
                        .firstName(
                                user.getName() != null ? user.getName().split(" ")[0] : "Driver")
                        .lastName(
                                user.getName() != null && user.getName().split(" ").length > 1
                                        ? user.getName().substring(user.getName().indexOf(' ') + 1)
                                        : "")
                        .password(driverPassword)
                        .enabled(true)
                        .emailVerified(false)
                        .build();
        String keycloakUserId = keycloakAdminService.createUserInKeycloak(keycloakUserDto);
        user.setKeycloakId(keycloakUserId);

        user.setEnabled(true);
        userRepository.save(user);
        driverDept.addMember(user);
        departmentRepository.save(driverDept);
        userRepository.save(user);

        // HR employee record (same /hr/employee/init contract UserServiceImpl uses)
        Map<String, Object> compensation = new LinkedHashMap<>();
        Object comp = body.get("compensation");
        if (comp instanceof Map<?, ?> c)
            c.forEach((k, v) -> compensation.put(String.valueOf(k), v));
        compensation.putIfAbsent("bonuses", new ArrayList<>());
        compensation.putIfAbsent("deductions", new ArrayList<>());
        Object banks = body.get("bankRecords");
        compensation.putIfAbsent("bankRecords", banks != null ? banks : new ArrayList<>());

        Map<String, Object> hrPayload = new LinkedHashMap<>();
        hrPayload.put("employeeId", user.getId());
        hrPayload.put("fullName", user.getName());
        hrPayload.put("email", user.getEmail());
        hrPayload.put("orgId", user.getOrganization().getId());
        hrPayload.put("orgName", user.getOrganization().getOrgName());
        hrPayload.put(
                "department",
                driverDept.getDepartmentName() != null ? driverDept.getDepartmentName() : "Operations");
        hrPayload.put("title", orDefault(objStr(body.get("title")), "Driver"));
        hrPayload.put("remarks", objStr(body.get("notes")));
        hrPayload.put("timestamp", new Timestamp(System.currentTimeMillis()));
        hrPayload.put("personalEmail", user.getPersonalEmail());
        hrPayload.put("compensation", compensation);
        hrPayload.put("employeeName", user.getName());
        hrPayload.put("employeeEmail", user.getEmail());
        hrPayload.put("employeePersonalEmail", user.getPersonalEmail());
        hrPayload.put(
                "gender", user.getGender() != null ? user.getGender().name() : "MALE");

        Map<String, String> headers = authHeaders(null);

        ResponseEntity<String> hrResponse =
                restService.iamRestCall(
                        UriComponentsBuilder.fromUriString(hr.getHrEmployeeInit()).toUriString(),
                        hrPayload,
                        headers,
                        HttpMethod.POST,
                        user.getId());

        Long hrId = null;
        Map<String, Object> urls = new LinkedHashMap<>();
        if (hrResponse.getStatusCode().is2xxSuccessful()) {
            Map<String, Object> respBody = restService.parseJsonResponse(hrResponse.getBody());
            if (respBody == null)
                throw new IllegalStateException("HR initialization returned an empty body");
            Object hr = respBody.get("hrId");
            if (hr instanceof Number n) hrId = n.longValue();
            for (String k :
                    List.of("joiningLetterUrl", "letterOfIntentUrl", "compensationCardUrl"))
                if (respBody.get(k) != null) urls.put(k, String.valueOf(respBody.get(k)));
        } else {
            throw new IllegalStateException(
                    "HR initialization failed with status " + hrResponse.getStatusCode()
                            + ": " + hrResponse.getBody());
        }
        return new CreatedEmployee(user, driverPassword, hrId, urls);
    }

    /**
     * DRIVER role + Operations department of the org, created if missing.
     */
    private Department ensureDriverDepartment(Organization organization, Role driverRole) {
        return departmentRepository.findByOrgId(organization.getId()).stream()
                .filter(d -> "Operations".equalsIgnoreCase(d.getDepartmentName()))
                .findFirst()
                .orElseGet(() -> {
                    Department dept = new Department();
                    dept.setDepartmentName("Operations");
                    dept.setOrganization(organization);
                    dept.setCreatedAt(new Timestamp(System.currentTimeMillis()));
                    dept.getRoles().add(driverRole);
                    return departmentRepository.save(dept);
                });
    }

    /**
     * Driver-record fields only (strips employee/IAM-only fields).
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> driverDtoFrom(Map<String, Object> body) {
        Map<String, Object> dto = new LinkedHashMap<>();
        for (String k :
                List.of(
                        "driverCode",
                        "fullName",
                        "phone",
                        "email",
                        "licenseNumber",
                        "licenseClass",
                        "licenseExpiry",
                        "status",
                        "safetyScore",
                        "onTimeRate",
                        "totalTrips",
                        "notes",
                        "hrEmployeeId")) {
            Object v = body.get(k);
            if (v != null && !String.valueOf(v).isBlank()) dto.put(k, v);
        }
        return dto;
    }

    /**
     * Null-safe profile application for a linked (existing) IAM user.
     */
    private void applyProfile(User user, Map<String, Object> body) {
        String v = objStr(body.get("fullName"));
        if (v != null && !v.isBlank()) user.setName(v);
        if ((v = objStr(body.get("phone"))) != null) user.setPhone(v);
        if ((v = objStr(body.get("address"))) != null) user.setAddress(v);
        if ((v = objStr(body.get("personalEmail"))) != null) user.setPersonalEmail(v);
        Gender g = parseGender(objStr(body.get("gender")));
        if (g != null) user.setGender(g);
        String age = objStr(body.get("age"));
        if (age != null && !age.isBlank()) user.setAge(Integer.valueOf(age));
        Date dob = parseIsoDate(objStr(body.get("dateOfBirth")));
        if (dob != null) user.setDateOfBirth(dob);
    }

    private Gender parseGender(String g) {
        if (g == null || g.isBlank()) return null;
        return switch (g.trim().toUpperCase()) {
            case "M", "MALE" -> Gender.MALE;
            case "F", "FEMALE" -> Gender.FEMALE;
            case "O", "OTHER" -> Gender.OTHER;
            default -> null;
        };
    }

    private Date parseIsoDate(String v) {
        if (v == null || v.isBlank()) return null;
        try {
            return Date.valueOf(v);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String objStr(Object v) {
        return v != null ? String.valueOf(v) : null;
    }

    private String orDefault(String v, String fallback) {
        return v != null && !v.isBlank() ? v : fallback;
    }

    private Map<String, Object> respToMap(ResponseEntity<?> resp) {
        if (resp == null || resp.getBody() == null) return null;
        if (resp.getBody() instanceof Map<?, ?> m) {
            Map<String, Object> out = new LinkedHashMap<>();
            m.forEach((k, v) -> out.put(String.valueOf(k), v));
            return out;
        }
        return restService.parseJsonResponse(String.valueOf(resp.getBody()));
    }

    /**
     * Random 12-char password with at least one char of each class.
     */
    private String generatedPassword() {
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String specialChars = "!@#$%^&*";
        String allChars = uppercase + lowercase + digits + specialChars;
        java.util.Random random = new java.util.Random();
        StringBuilder password = new StringBuilder();
        password.append(uppercase.charAt(random.nextInt(uppercase.length())));
        password.append(lowercase.charAt(random.nextInt(lowercase.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(specialChars.charAt(random.nextInt(specialChars.length())));
        for (int i = 0; i < 8; i++)
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        return password.toString();
    }
}
