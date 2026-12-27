package com.nexus.iam.service.implementations;

import com.nexus.iam.dto.*;
import com.nexus.iam.entities.*;
import com.nexus.iam.exception.ResourceNotFoundException;
import com.nexus.iam.exception.ServiceLevelException;
import com.nexus.iam.exception.UnauthorizedException;
import com.nexus.iam.properties.DmsWebConstants;
import com.nexus.iam.properties.HrWebConstants;
import com.nexus.iam.repository.DepartmentRepository;
import com.nexus.iam.repository.OrganizationRepository;
import com.nexus.iam.repository.RoleRepository;
import com.nexus.iam.repository.UserRepository;
import com.nexus.iam.service.interfaces.KeycloakAdminService;
import com.nexus.iam.service.interfaces.KeycloakAuthenticationService;
import com.nexus.iam.service.interfaces.KeycloakUserSyncService;
import com.nexus.iam.utils.CommonConstants;
import com.nexus.iam.utils.CommonUtils;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Keycloak Authentication Service Implementation
 *
 * <p>Handles all Keycloak-specific authentication operations including: - Direct Access Grant
 * (Resource Owner Password Credentials) flow - User registration in Keycloak - Token refresh - User
 * data extraction and sync to IAM database
 *
 * <p>Features: - Circuit breaker for fault tolerance - Retry logic for transient failures -
 * Comprehensive logging - User lazy-load synchronization
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakAuthenticationServiceImpl implements KeycloakAuthenticationService {

    private final KeycloakUserSyncService keycloakUserSyncService;
    private final KeycloakAdminService keycloakAdminService;
    private final OrganizationRepository organizationRepository;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final JwtDecoder jwtDecoder;
    private final WebConstants webConstants;
    private final DmsWebConstants dms;
    private final HrWebConstants hr;
    private final RestService restService;
    private final ModelMapper modelMapper;
    private final RestClient restClient;
    private final CommonUtils commonUtils;

    /**
     * Authenticate user with Keycloak using Direct Access Grant
     *
     * <p>This endpoint allows your frontend to authenticate directly with your API without
     * redirecting to Keycloak UI.
     *
     * @param email    User email (username in Keycloak)
     * @param password User password
     * @return LoginResponse with Keycloak tokens and user data
     */
    @Override
    @CircuitBreaker(name = "keycloak-auth", fallbackMethod = "loginFallback")
    @Retry(name = "keycloak-auth")
    public ResponseEntity<LoginResponse> login(String email, String password) {
        try {
            // Validate input
            if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
                log.warn("Login attempt with missing email or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            log.info("Keycloak login attempt for user: {}", email);

            // Step 1: Authenticate with Keycloak using Direct Access Grant
            Map<String, Object> tokenResponse = authenticateWithKeycloak(email, password);

            if (tokenResponse == null || !tokenResponse.containsKey("access_token")) {
                log.warn("Keycloak authentication failed for user: {}", email);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            String accessToken = (String) tokenResponse.get("access_token");
            String refreshToken = (String) tokenResponse.get("refresh_token");
            Long expiresIn = ((Number) tokenResponse.getOrDefault("expires_in", 300L)).longValue();

            log.debug("Keycloak authentication successful for user: {}", email);

            // Step 2: Validate token and sync user to database
            return validateAndSyncUser(accessToken, refreshToken, expiresIn);

        } catch (UnauthorizedException e) {
            // Business logic exception - return 401 without triggering circuit breaker
            log.error("Unauthorized login attempt: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (Exception e) {
            // Service-level exception - let circuit breaker handle it
            log.error("Error during Keycloak login: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "login",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    /**
     * Register new user in Keycloak and sync to IAM database
     *
     * <p>This comprehensive registration process: 1. Validates user registration data 2. Creates user
     * in Keycloak using Keycloak Admin API 3. Creates organization and user in IAM database 4.
     * Handles roles (creates if doesn't exist, assigns to user in both Keycloak and DB) 5. Creates
     * department and links to user 6. Uploads profile photo to DMS microservice 7. Initializes HR
     * employee record in HR microservice 8. Automatically logs in the user and returns Keycloak
     * tokens
     *
     * @param userRegisterDto User registration data including email, password, name, organization,
     *                        etc.
     * @param profilePhoto    Optional profile picture MultipartFile
     * @return LoginResponse with authenticated tokens and user data
     */
    @Override
    @CircuitBreaker(name = "keycloak-auth", fallbackMethod = "registerFallback")
    @Retry(name = "keycloak-auth")
    @Transactional
    public ResponseEntity<LoginResponse> register(
            UserRegisterDto userRegisterDto, MultipartFile profilePhoto) {
        try {
            // Step 1: VALIDATION
            if (ObjectUtils.isEmpty(userRegisterDto)) {
                throw new UnauthorizedException(
                        "Unauthorized", "User registration data cannot be null or empty");
            }

            if (ObjectUtils.isEmpty(userRegisterDto.getName())
                    || ObjectUtils.isEmpty(userRegisterDto.getEmail())
                    || ObjectUtils.isEmpty(userRegisterDto.getPassword())) {
                throw new UnauthorizedException("Unauthorized", "Name, email, and password are required");
            }

            if (ObjectUtils.isEmpty(userRegisterDto.getOrgType())
                    || ObjectUtils.isEmpty(userRegisterDto.getOrgName())) {
                throw new UnauthorizedException("Unauthorized", "Organization Type and Name are required");
            }

            log.info("Starting registration process for user: {}", userRegisterDto.getEmail());

            // Check if email already exists in database
            if (userRepository.existsByEmail(userRegisterDto.getEmail())) {
                log.warn(
                        "Registration attempt with existing email in IAM database: {}",
                        userRegisterDto.getEmail());
                throw new UnauthorizedException("Unauthorized", "Email already exists");
            }

            // Step 2: CREATE USER IN KEYCLOAK (Outside transaction to prevent rollback)
            log.debug("Creating user in Keycloak: {}", userRegisterDto.getEmail());
            KeycloakUserDto keycloakUserDto =
                    KeycloakUserDto.builder()
                            .username(userRegisterDto.getEmail())
                            .email(userRegisterDto.getEmail())
                            .firstName(
                                    userRegisterDto.getName().split(" ").length > 0
                                            ? userRegisterDto.getName().split(" ")[0]
                                            : userRegisterDto.getName())
                            .lastName(
                                    userRegisterDto.getName().split(" ").length > 1
                                            ? String.join(
                                            " ",
                                            java.util.Arrays.copyOfRange(
                                                    userRegisterDto.getName().split(" "),
                                                    1,
                                                    userRegisterDto.getName().split(" ").length))
                                            : "")
                            .password(userRegisterDto.getPassword())
                            .enabled(true)
                            .emailVerified(false)
                            .build();

            String keycloakUserId;
            try {
                keycloakUserId = keycloakAdminService.createUserInKeycloak(keycloakUserDto);
                log.info("User created in Keycloak with ID: {}", keycloakUserId);
            } catch (RuntimeException runtimeEx) {
                // Check if it's a 409 Conflict (user already exists)
                if (runtimeEx.getCause()
                        instanceof org.springframework.web.client.HttpClientErrorException.Conflict) {
                    log.warn("User already exists in Keycloak: {}", userRegisterDto.getEmail());
                    throw new UnauthorizedException(
                            "Unauthorized", "User with this email already exists in Keycloak");
                }
                throw runtimeEx;
            }

            // Step 2b: CREATE DATABASE USER IN TRANSACTION
            return createUserInDatabase(userRegisterDto, profilePhoto, keycloakUserId);

        } catch (Exception e) {
            log.error("Error during user registration: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "register",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    /**
     * .body(Map.of("error", "Registration failed: " + e.getMessage())); } }
     *
     * <p>/** Create user in database and related entities (in separate transaction) This allows
     * Keycloak user to persist even if database operations fail
     */
    @Transactional
    protected ResponseEntity<LoginResponse> createUserInDatabase(
            UserRegisterDto userRegisterDto, MultipartFile profilePhoto, String keycloakUserId) {
        try {
            // Step 3: CREATE ORGANIZATION
            log.debug("Creating organization for user: {}", userRegisterDto.getEmail());
            Organization org = new Organization();
            org.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            org.setOrgName(userRegisterDto.getOrgName());
            org.setOrgType(userRegisterDto.getOrgType());
            org.setTrustScore(0d);
            org = organizationRepository.save(org);
            log.debug("Organization created with ID: {}", org.getId());

            // Step 4: CREATE USER IN DATABASE
            log.debug("Creating user in IAM database");
            User user = modelMapper.map(userRegisterDto, User.class);
            user.setCreatedAt(Timestamp.valueOf(java.time.LocalDateTime.now()));
            user.setOrganization(org);
            user.setKeycloakId(keycloakUserId); // Store Keycloak user ID for sync
            user.setEnabled(true);
            user.setAccountNonExpired(true);
            user.setAccountNonLocked(true);
            user.setCredentialsNonExpired(true);
            // Note: Password is managed by Keycloak, not stored in database
            user.setPassword("keycloak-managed");

            // Step 5: HANDLE ROLES
            log.debug("Handling user roles");
            String roleName =
                    !ObjectUtils.isEmpty(userRegisterDto.getRole()) ? userRegisterDto.getRole() : "USER";

            // Create role in Keycloak if it doesn't exist
            KeycloakRoleDto keycloakRole = keycloakAdminService.getRoleByName(roleName);
            String keycloakRoleId;
            if (keycloakRole == null) {
                log.debug("Creating role in Keycloak: {}", roleName);
                keycloakRoleId = keycloakAdminService.createRoleInKeycloak(roleName);
            } else {
                keycloakRoleId = keycloakRole.getId();
            }

            // Assign role to user in Keycloak
            log.debug("Assigning role to user in Keycloak");
            keycloakAdminService.assignRoleToUser(keycloakUserId, keycloakRoleId, roleName);

            // Create or get role in database
            Role dbRole;
            if (roleRepository.existsByName(roleName)) {
                dbRole = roleRepository.findByName(roleName).get();
            } else {
                Role newRole = new Role();
                newRole.setName(roleName);
                dbRole = roleRepository.save(newRole);
            }
            user.getRoles().add(dbRole);

            // Save user to database
            user = userRepository.save(user);
            log.info("User created in IAM database with ID: {}", user.getId());

            // Step 6: CREATE DEPARTMENT
            log.debug("Creating department for user");
            Department department = new Department();
            department.setDepartmentName(
                    !ObjectUtils.isEmpty(userRegisterDto.getDepartment())
                            ? userRegisterDto.getDepartment()
                            : "General");
            department.setDepartmentHead(user);
            department.setOrganization(org);
            department.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            department.getRoles().add(dbRole);
            departmentRepository.save(department);
            log.debug("Department created for user");

            // Step 7: UPLOAD PROFILE PHOTO TO DMS (non-blocking)
            if (!ObjectUtils.isEmpty(profilePhoto)) {
                handleProfilePhotoUpload(user, org, profilePhoto);
            }

            // Step 8: INITIALIZE HR EMPLOYEE RECORD (non-blocking)
            handleHRInitialization(user, org, userRegisterDto);

            // Step 9: AUTO-LOGIN - Authenticate user with Keycloak
            log.debug("Auto-logging in user via Keycloak");
            return login(userRegisterDto.getEmail(), userRegisterDto.getPassword());

        } catch (Exception e) {
            log.error("Error creating user in database: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "register",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    /**
     * Handle profile photo upload (non-blocking - exceptions don't fail registration)
     */
    private void handleProfilePhotoUpload(User user, Organization org, MultipartFile profilePhoto) {
        log.debug("Uploading profile photo to DMS");
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(dms.getDmsUploadCommon());
            Map<String, Object> dmsDto = new HashMap<>();
            dmsDto.put("userId", user.getId());
            dmsDto.put("fileName", user.getId() + "_profile_pic");
            dmsDto.put("remarks", "Profile Photo Upload");
            dmsDto.put("documentType", "PROFILE_IMAGE");
            dmsDto.put("orgId", org != null ? org.getId() : null);
            dmsDto.put("orgType", org != null ? org.getOrgType().toString() : null);

            Map<String, Object> docPayload = new HashMap<>();
            docPayload.put("dto", dmsDto);
            docPayload.put("file", profilePhoto);

            Map<String, String> dmsHeaders = new HashMap<>();
            dmsHeaders.put(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE);
            Map<String, Object> authenticateWithKeycloak =
                    authenticateWithKeycloak(
                            webConstants.getGenericUserId(), webConstants.getGenericPassword());
            if (authenticateWithKeycloak == null
                    || !authenticateWithKeycloak.containsKey("access_token")) {
                log.warn("Unable to authenticate generic user for DMS upload");
                return;
            }
            String genericAccessToken = (String) authenticateWithKeycloak.get("access_token");
            dmsHeaders.put(HttpHeaders.AUTHORIZATION, "Bearer " + genericAccessToken);

            ResponseEntity<String> dmsResponse =
                    restService.iamRestCall(
                            builder.toUriString(), docPayload, dmsHeaders, HttpMethod.POST, user.getId());

            if (dmsResponse.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> respBody = restService.parseJsonResponse(dmsResponse.getBody());
                if (respBody != null && respBody.containsKey("documentUrl")) {
                    user.setProfilePhoto(respBody.get("documentUrl").toString());
                    userRepository.save(user);
                    log.debug("Profile photo set for user");
                }
            }
        } catch (Exception e) {
            log.warn("Failed to upload profile photo: {}", e.getMessage());
            // Non-blocking - registration continues even if photo upload fails
        }
    }

    /**
     * Handle HR employee initialization (non-blocking - exceptions don't fail registration)
     */
    private void handleHRInitialization(
            User user, Organization org, UserRegisterDto userRegisterDto) {
        log.debug("Initializing HR employee record");
        try {
            Map<String, Object> hrPayload = new HashMap<>();
            hrPayload.put("employeeId", user.getId());
            hrPayload.put("fullName", user.getName());
            hrPayload.put("email", user.getEmail());
            hrPayload.put("orgId", org.getId());
            hrPayload.put(
                    "department",
                    !ObjectUtils.isEmpty(userRegisterDto.getDepartment())
                            ? userRegisterDto.getDepartment()
                            : "General");
            hrPayload.put(
                    "title",
                    !ObjectUtils.isEmpty(userRegisterDto.getTitle())
                            ? userRegisterDto.getTitle()
                            : "Employee");
            hrPayload.put("remarks", "New User Registration via Keycloak");
            hrPayload.put("timestamp", new Timestamp(System.currentTimeMillis()));
            hrPayload.put(
                    "personalEmail",
                    !ObjectUtils.isEmpty(userRegisterDto.getPersonalEmail())
                            ? userRegisterDto.getPersonalEmail()
                            : userRegisterDto.getEmail());
            hrPayload.put(
                    "compensation",
                    !ObjectUtils.isEmpty(userRegisterDto.getCompensation())
                            ? userRegisterDto.getCompensation()
                            : 0);

            Map<String, String> hrHeaders = new HashMap<>();
            hrHeaders.put(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            Map<String, Object> authenticateWithKeycloak =
                    authenticateWithKeycloak(
                            webConstants.getGenericUserId(), webConstants.getGenericPassword());
            if (authenticateWithKeycloak == null
                    || !authenticateWithKeycloak.containsKey("access_token")) {
                log.warn("Unable to authenticate generic user for HR initialization");
                return;
            }
            String genericAccessToken = (String) authenticateWithKeycloak.get("access_token");
            hrHeaders.put(HttpHeaders.AUTHORIZATION, "Bearer " + genericAccessToken);

            UriComponentsBuilder hrBuilder = UriComponentsBuilder.fromUriString(hr.getHrEmployeeInit());
            ResponseEntity<String> hrResponse =
                    restService.iamRestCall(
                            hrBuilder.toUriString(), hrPayload, hrHeaders, HttpMethod.POST, user.getId());

            if (hrResponse.getStatusCode().is2xxSuccessful()) {
                log.debug("HR employee record initialized");
            } else {
                log.warn("HR initialization returned status: {}", hrResponse.getStatusCode());
            }
        } catch (Exception e) {
            log.warn("Failed to initialize HR record: {}", e.getMessage());
            // Non-blocking - registration continues even if HR init fails
        }
    }

    /**
     * Register endpoint for JSON requests (without file upload) Routes to the main register method
     * with null profile photo
     *
     * @param userRegisterDto User registration data
     * @return LoginResponse or error
     */
    @Override
    @Transactional
    public ResponseEntity<LoginResponse> register(UserRegisterDto userRegisterDto) {
        return register(userRegisterDto, null);
    }

    /**
     * Refresh access token using refresh token from Keycloak
     *
     * <p>Returns the same full LoginResponse as the login endpoint with user data, org, and role
     * information.
     *
     * @param refreshToken Keycloak refresh token
     * @return LoginResponse with new tokens, user data, org, and role
     */
    @Override
    // @CircuitBreaker(name = "keycloak-auth", fallbackMethod =
    // "refreshTokenFallback")
    @Retry(name = "keycloak-auth")
    public ResponseEntity<LoginResponse> refreshToken(String refreshToken) {
        try {
            if (refreshToken == null || refreshToken.isEmpty()) {
                log.warn("Token refresh called without refresh token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            log.debug("Refreshing access token with Keycloak");

            String tokenUrl = webConstants.getKeycloakTokenUrl();

            // Build the request body for form-encoded data using MultiValueMap
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "refresh_token");
            body.add("refresh_token", refreshToken);
            body.add("client_id", webConstants.getKeycloakClientId());
            body.add("client_secret", webConstants.getKeycloakClientSecret());

            ResponseEntity<Map> response =
                    restClient
                            .post()
                            .uri(tokenUrl)
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .body(body)
                            .retrieve()
                            .toEntity(Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> tokens = response.getBody();
                String newAccessToken = (String) tokens.get("access_token");
                String newRefreshToken = (String) tokens.getOrDefault("refresh_token", refreshToken);
                Long expiresIn = ((Number) tokens.getOrDefault("expires_in", 300L)).longValue();

                log.info("Token refreshed successfully");

                // Return the same full LoginResponse as login endpoint
                // This includes user data, org, and role information
                return validateAndSyncUser(newAccessToken, newRefreshToken, expiresIn);
            }

            log.error("Token refresh failed with status: {}", response.getStatusCode());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (UnauthorizedException e) {
            // Business logic exception - return 401 without triggering circuit breaker
            log.error("Unauthorized token refresh: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (Exception e) {
            // Service-level exception - let circuit breaker handle it
            log.error("Error refreshing token: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "refreshToken",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    /**
     * Authenticate with Keycloak using Direct Access Grant (Resource Owner Password Credentials)
     *
     * <p>This is the key method that exchanges email/password for Keycloak tokens without requiring
     * the user to visit Keycloak UI.
     *
     * <p>Request to Keycloak: - grant_type=password - client_id, client_secret - username (email),
     * password - scope (openid profile email)
     *
     * @param username Email (Keycloak username)
     * @param password Password
     * @return Token response from Keycloak or null if failed
     */
    @Override
    public Map<String, Object> authenticateWithKeycloak(String username, String password) {
        try {
            log.debug("Authenticating with Keycloak Direct Access Grant for user: {}", username);

            String tokenUrl = webConstants.getKeycloakTokenUrl();

            // Build the request body for Direct Access Grant using MultiValueMap for form
            // encoding
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add(
                    "grant_type", "password"); // Direct Access Grant (Resource Owner Password Credentials)
            body.add("client_id", webConstants.getKeycloakClientId());
            body.add("client_secret", webConstants.getKeycloakClientSecret());
            body.add("username", username); // Email as username
            body.add("password", password);
            body.add("scope", "openid profile email"); // Requested scopes

            log.debug("Sending Direct Access Grant request to Keycloak token endpoint");

            ResponseEntity<Map> response =
                    restClient
                            .post()
                            .uri(tokenUrl)
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .body(body)
                            .retrieve()
                            .toEntity(Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("Keycloak Direct Access Grant successful for user: {}", username);
                return response.getBody();
            }

            // Check for error response from Keycloak
            if (response.getStatusCode().is4xxClientError()) {
                Map<String, Object> errorBody = response.getBody();
                String error =
                        errorBody != null ? (String) errorBody.get("error_description") : "Unknown error";
                log.error("Keycloak authentication failed for user {}: {}", username, error);
                return null;
            }

            log.error(
                    "Keycloak Direct Access Grant failed with status: {} for user: {}",
                    response.getStatusCode(),
                    username);
            return null;

        } catch (Exception e) {
            log.error("Error during Keycloak Direct Access Grant: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Validate JWT token and sync user to IAM database (lazy-load pattern)
     *
     * <p>Process: 1. Decode and validate JWT signature using Keycloak's public key 2. Extract user
     * data from JWT claims 3. Extract roles from JWT 4. Sync user to IAM database (create if new,
     * update if exists) 5. Return LoginResponse with synced user data
     *
     * @param accessToken  Keycloak access token
     * @param refreshToken Keycloak refresh token
     * @param expiresIn    Token expiration in seconds
     * @return LoginResponse with user data and tokens
     */
    @Override
    public ResponseEntity<LoginResponse> validateAndSyncUser(
            String accessToken, String refreshToken, Long expiresIn) {
        try {
            log.debug("Validating and syncing user from Keycloak token");

            // log.debug("JWT signature validated successfully");

            // Step 2: Extract user data from JWT claims
            var userDto = keycloakUserSyncService.extractUserFromToken(accessToken);
            if (userDto == null) {
                log.error("Failed to extract user data from Keycloak token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            // Step 3: Extract roles from JWT
            Set<String> roles = keycloakUserSyncService.extractRolesFromToken(accessToken);
            log.debug("Extracted roles from Keycloak token: {}", roles);

            // Step 4: Sync user to IAM database (lazy-load on first login)
            Long userId = keycloakUserSyncService.syncUserFromKeycloak(userDto, roles);
            log.info("User synced to IAM database: userId={}, email={}", userId, userDto.getEmail());

            // Step 5: Load user and organization from database
            User syncedUser =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found after sync"));
            Long orgId =
                    syncedUser.getOrganization() != null ? syncedUser.getOrganization().getId() : null;

            // Get the primary application role (first non-system role, or ADMIN/USER based
            // on what's in DB)
            String primaryRole = "ROLE_USER";
            if (!syncedUser.getRoles().isEmpty()) {
                primaryRole =
                        syncedUser.getRoles().stream()
                                .map(role -> "ROLE_" + role.getName())
                                .filter(
                                        role ->
                                                !role.contains("offline")
                                                        && !role.contains("default-roles")
                                                        && !role.contains("uma_"))
                                .findFirst()
                                .orElse("ROLE_USER");
            }
            log.debug(
                    "User org association: userId={}, orgId={}, primaryRole={}", userId, orgId, primaryRole);

            // Step 6: Build response
            LoginResponse response =
                    LoginResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken != null ? refreshToken : accessToken)
                            .tokenType("Bearer")
                            .expiresIn(expiresIn)
                            .email(userDto.getEmail())
                            .phone(syncedUser.getPhone())
                            .name(userDto.getFirstName() + " " + userDto.getLastName())
                            .userId(userId)
                            .orgId(orgId)
                            .role(primaryRole)
                            .build();

            log.info("Keycloak authentication completed successfully for user: {}", userDto.getEmail());
            return ResponseEntity.ok(response);

        } catch (UnauthorizedException e) {
            // Business logic exception - return 401 without triggering circuit breaker
            log.error("Unauthorized token validation: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (Exception e) {
            // Service-level exception - let circuit breaker handle it
            log.error("Error validating and syncing user: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "validateAndSyncUser",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    // ===== Fallback Methods =====

    public ResponseEntity<?> loginFallback(String email, String password, Throwable e) {
        log.error("Circuit breaker fallback for login: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Keycloak authentication service temporarily unavailable"));
    }

    public ResponseEntity<?> registerFallback(
            UserRegisterDto userRegisterDto, MultipartFile profilePhoto, Throwable e) {
        log.error("Circuit breaker fallback for register: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Keycloak registration service temporarily unavailable"));
    }

    public ResponseEntity<?> refreshTokenFallback(String refreshToken, Throwable e) {
        log.error("Circuit breaker fallback for refresh token: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Keycloak token refresh service temporarily unavailable"));
    }

    /**
     * Verify Keycloak JWT token validity and extract claims
     *
     * @param token Keycloak JWT token
     * @return Token claims and validity information with "isValid" key
     */
    @Override
    public Map<String, String> verifyToken(String token) {
        try {
            if (token == null || token.isEmpty()) {
                log.warn("Verify token called with null/empty token");
                return Map.of("isValid", "false", "error", "Token is required");
            }

            log.debug("Verifying Keycloak token");

            // Decode and validate JWT signature using Keycloak's public key
            Jwt jwt = jwtDecoder.decode(token);
            log.info("Keycloak token verified successfully");

            // Extract key claims
            Map<String, String> result = new HashMap<>();
            result.put("isValid", "true");
            result.put("subject", jwt.getSubject());
            result.put("issuedAt", jwt.getIssuedAt() != null ? jwt.getIssuedAt().toString() : "N/A");
            result.put("expiresAt", jwt.getExpiresAt() != null ? jwt.getExpiresAt().toString() : "N/A");
            result.put("issuer", jwt.getIssuer() != null ? jwt.getIssuer().toString() : "N/A");

            // Add email if available
            String email = jwt.getClaimAsString("email");
            if (email != null) {
                result.put("email", email);
            }

            // Add name if available
            String name = jwt.getClaimAsString("name");
            if (name != null) {
                result.put("name", name);
            }

            log.debug("Token verification successful, claims extracted");
            return result;

        } catch (Exception e) {
            log.error("Error verifying Keycloak token: {}", e.getMessage(), e);
            Map<String, String> errorResult = new HashMap<>();
            errorResult.put("isValid", "false");
            errorResult.put("error", "Token verification failed: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * Decrypt/Extract all claims from Keycloak JWT token
     *
     * @param token Keycloak JWT token
     * @return All token claims
     */
    @Override
    public Map<String, Object> decryptToken(String token) {
        try {
            if (token == null || token.isEmpty()) {
                log.warn("Decrypt token called with null/empty token");
                return Map.of("error", "Token is required");
            }

            if (token.startsWith("Bearer"))
                token = token.substring(7).trim(); // Remove "Bearer " prefix if present

            log.debug("Decrypting Keycloak token");

            // Decode and validate JWT signature
            Jwt jwt = jwtDecoder.decode(token);
            log.info("Keycloak token decrypted successfully");

            // Extract all claims
            Map<String, Object> claims = new HashMap<>();

            // Standard JWT claims
            claims.put("subject", jwt.getSubject());
            claims.put("issuedAt", jwt.getIssuedAt() != null ? jwt.getIssuedAt().toEpochMilli() : null);
            claims.put(
                    "expiresAt", jwt.getExpiresAt() != null ? jwt.getExpiresAt().toEpochMilli() : null);
            claims.put("issuer", jwt.getIssuer() != null ? jwt.getIssuer().toString() : null);
            claims.put("audience", jwt.getAudience());
            claims.put(
                    "notBefore", jwt.getNotBefore() != null ? jwt.getNotBefore().toEpochMilli() : null);

            // Add all additional claims
            jwt.getClaims()
                    .forEach(
                            (key, value) -> {
                                if (!claims.containsKey(key)) {
                                    claims.put(key, value);
                                }
                            });

            /**
             * private boolean isValid; private List<Map<String, String>> roles; private long expiration;
             * private long issuedAt; private String type; private Long userId; private Long orgId;
             * private String username; private String email;
             */
            User user =
                    userRepository
                            .findByEmail(claims.get("email").toString())
                            .orElseThrow(
                                    () ->
                                            new ResourceNotFoundException(
                                                    "User", "email", claims.getOrDefault("email", "").toString()));

            claims.put("isValid", true);
            claims.put("userId", user.getId());
            claims.put("orgId", user.getOrganization() != null ? user.getOrganization().getId() : null);
            claims.put("username", user.getName());
            claims.put("roles", user.getRoles());

            log.debug("All token claims extracted successfully");
            return claims;

        } catch (Exception e) {
            log.error("Error decrypting Keycloak token: {}", e.getMessage(), e);
            return Map.of("error", "Token decryption failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> registerApplicant(
            ApplicantRegisterDto userRegisterDto, MultipartFile profilePicture) {
        try {
            // Step 1: VALIDATION
            if (ObjectUtils.isEmpty(userRegisterDto)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "User registration data cannot be null or empty"));
            }

            if (ObjectUtils.isEmpty(userRegisterDto.getFirstName())
                    || ObjectUtils.isEmpty(userRegisterDto.getPersonalEmail())
                    || ObjectUtils.isEmpty(userRegisterDto.getPassword())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "First name, personal email, and password are required"));
            }

            // Check if email already exists in database
            if (userRepository.existsByPersonalEmail(userRegisterDto.getPersonalEmail())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Email already exists in the system"));
            }

            // Step 2: CREATE USER IN KEYCLOAK (Outside transaction to prevent rollback)
            KeycloakUserDto keycloakUserDto =
                    KeycloakUserDto.builder()
                            .username(userRegisterDto.getPersonalEmail())
                            .email(userRegisterDto.getPersonalEmail())
                            .firstName(userRegisterDto.getFirstName())
                            .lastName(userRegisterDto.getLastName() != null ? userRegisterDto.getLastName() : "")
                            .password(userRegisterDto.getPassword())
                            .enabled(true)
                            .emailVerified(false)
                            .build();

            String keycloakUserId;
            try {
                keycloakUserId = keycloakAdminService.createUserInKeycloak(keycloakUserDto);
            } catch (RuntimeException runtimeEx) {
                // Check if it's a 409 Conflict (user already exists)
                if (runtimeEx.getCause()
                        instanceof org.springframework.web.client.HttpClientErrorException.Conflict) {
                    throw new UnauthorizedException(
                            "Unauthorized", "User with this email already exists in Keycloak");
                }
                throw runtimeEx;
            }

            // Step 3: CREATE USER IN DATABASE (Transactional)
            User user = new User();
            user.setAge(userRegisterDto.getAge());
            user.setGender(userRegisterDto.getGender());
            user.setPersonalEmail(userRegisterDto.getPersonalEmail());
            user.setPhone(userRegisterDto.getPhone());
            user.setAddress(userRegisterDto.getAddress());
            user.setDateOfBirth(userRegisterDto.getDateOfBirth());
            user.setName(
                    userRegisterDto.getFirstName()
                            + " "
                            + (userRegisterDto.getLastName() != null ? userRegisterDto.getLastName() : ""));
            user.setCreatedAt(Timestamp.valueOf(java.time.LocalDateTime.now()));
            user.setKeycloakId(keycloakUserId); // Store Keycloak user ID for sync
            user.setEnabled(true);
            user.setAccountNonExpired(true);
            user.setAccountNonLocked(true);
            user.setCredentialsNonExpired(true);
            user.setPassword("keycloak-managed"); // Password is managed by Keycloak
            String roleName = CommonConstants.ROLE_APPLICANT;

            // Create role in Keycloak if it doesn't exist
            KeycloakRoleDto keycloakRole = keycloakAdminService.getRoleByName(roleName);
            String keycloakRoleId;
            if (keycloakRole == null) {
                keycloakRoleId = keycloakAdminService.createRoleInKeycloak(roleName);
            } else {
                keycloakRoleId = keycloakRole.getId();
            }

            // Assign role to user in Keycloak
            keycloakAdminService.assignRoleToUser(keycloakUserId, keycloakRoleId, roleName);

            // Create or get role in database
            Role dbRole;
            if (roleRepository.existsByName(roleName)) {
                dbRole = roleRepository.findByName(roleName).get();
            } else {
                Role newRole = new Role();
                newRole.setName(roleName);
                dbRole = roleRepository.save(newRole);
            }
            user.getRoles().add(dbRole);

            // handle profilepicture upload
            if (!ObjectUtils.isEmpty(profilePicture)) {
                handleProfilePhotoUpload(user, null, profilePicture);
            }

            // Save user to database
            User savedUser = userRepository.save(user);
            handleHRApplicantCreation(userRegisterDto, savedUser.getId());

            return handleLoginForApplicantUser(user.getPersonalEmail(), userRegisterDto.getPassword());
        } catch (Exception e) {
            log.error("Error registering applicant: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Applicant registration failed: " + e.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> loginApplicant(LoginRequest.ApplicantLoginRequest request) {
        try {
            if (request == null
                    || ObjectUtils.isEmpty(request.getPersonalEmail())
                    || ObjectUtils.isEmpty(request.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email and password are required"));
            }

            return handleLoginForApplicantUser(request.getPersonalEmail(), request.getPassword());
        } catch (Exception e) {
            log.error("Error during applicant login: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Applicant login failed: " + e.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> refreshApplicantToken(RefreshTokenRequest request) {
        try {
            if (request == null || ObjectUtils.isEmpty(request.getRefreshToken())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            String tokenUrl = webConstants.getKeycloakTokenUrl();

            // Build the request body for form-encoded data using MultiValueMap
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "refresh_token");
            body.add("refresh_token", request.getRefreshToken());
            body.add("client_id", webConstants.getKeycloakClientId());
            body.add("client_secret", webConstants.getKeycloakClientSecret());

            ResponseEntity<Map> response =
                    restClient
                            .post()
                            .uri(tokenUrl)
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .body(body)
                            .retrieve()
                            .toEntity(Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> tokens = response.getBody();
                String newAccessToken = (String) tokens.get("access_token");
                String newRefreshToken =
                        (String) tokens.getOrDefault("refresh_token", request.getRefreshToken());
                Long expiresIn = ((Number) tokens.getOrDefault("expires_in", 300L)).longValue();

                // Return the same full LoginResponse as login endpoint
                // This includes user data, org, and role information
                return validateAndSyncApplicantUser(newAccessToken, newRefreshToken, expiresIn);
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (Exception e) {
            // Service-level exception - let circuit breaker handle it
            log.error("Error refreshing token: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "refreshToken",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseEntity<LoginResponse> registerAdmin(AdminRegisterDto userRegisterDto) {
        try {
            // Step 1: VALIDATION
            if (ObjectUtils.isEmpty(userRegisterDto)) {
                throw new UnauthorizedException(
                        "Unauthorized", "Admin registration data cannot be null or empty");
            }

            if (ObjectUtils.isEmpty(userRegisterDto.getFirstName())
                    || ObjectUtils.isEmpty(userRegisterDto.getEmail())
                    || ObjectUtils.isEmpty(userRegisterDto.getPassword())) {
                throw new UnauthorizedException(
                        "Unauthorized", "First name, email, and password are required");
            }

            log.info("Starting admin registration process for user: {}", userRegisterDto.getEmail());

            // Check if email already exists in database
            if (userRepository.existsByEmail(userRegisterDto.getEmail())) {
                log.warn(
                        "Registration attempt with existing email in IAM database: {}",
                        userRegisterDto.getEmail());
                throw new UnauthorizedException("Unauthorized", "Email already exists");
            }

            // Step 2: CREATE USER IN KEYCLOAK (Outside transaction to prevent rollback)
            log.debug("Creating admin user in Keycloak: {}", userRegisterDto.getEmail());
            KeycloakUserDto keycloakUserDto =
                    KeycloakUserDto.builder()
                            .username(userRegisterDto.getEmail())
                            .email(userRegisterDto.getEmail())
                            .firstName(userRegisterDto.getFirstName())
                            .lastName(userRegisterDto.getLastName() != null ? userRegisterDto.getLastName() : "")
                            .password(userRegisterDto.getPassword())
                            .enabled(true)
                            .emailVerified(false)
                            .build();

            String keycloakUserId;
            try {
                keycloakUserId = keycloakAdminService.createUserInKeycloak(keycloakUserDto);
                log.info("Admin user created in Keycloak with ID: {}", keycloakUserId);
            } catch (RuntimeException runtimeEx) {
                // Check if it's a 409 Conflict (user already exists)
                if (runtimeEx.getCause()
                        instanceof org.springframework.web.client.HttpClientErrorException.Conflict) {
                    log.warn("User already exists in Keycloak: {}", userRegisterDto.getEmail());
                    throw new UnauthorizedException(
                            "Unauthorized", "User with this email already exists in Keycloak");
                }
                throw runtimeEx;
            }

            // Step 3: CREATE DATABASE USER IN TRANSACTION
            return createAdminUserInDatabase(userRegisterDto, keycloakUserId);

        } catch (Exception e) {
            log.error("Error during admin registration: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "registerAdmin",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    /**
     * Create admin user in database and related entities (in separate transaction) This allows
     * Keycloak user to persist even if database operations fail
     */
    @Transactional
    protected ResponseEntity<LoginResponse> createAdminUserInDatabase(
            AdminRegisterDto userRegisterDto, String keycloakUserId) {
        try {
            // Step 1: CREATE USER IN DATABASE (no organization for admin)
            log.debug("Creating admin user in IAM database");
            User user = new User();
            user.setName(
                    userRegisterDto.getFirstName()
                            + " "
                            + (userRegisterDto.getLastName() != null ? userRegisterDto.getLastName() : ""));
            user.setEmail(userRegisterDto.getEmail());
            user.setPhone(userRegisterDto.getPhone());
            user.setAddress(userRegisterDto.getAddress());
            user.setCreatedAt(Timestamp.valueOf(java.time.LocalDateTime.now()));
            user.setOrganization(null); // Admin users don't have an organization
            user.setKeycloakId(keycloakUserId); // Store Keycloak user ID for sync
            user.setEnabled(true);
            user.setAccountNonExpired(true);
            user.setAccountNonLocked(true);
            user.setCredentialsNonExpired(true);
            // Note: Password is managed by Keycloak, not stored in database
            user.setPassword("keycloak-managed");
            // Admin should NOT have profilePicture or personalEmail
            user.setProfilePhoto(null);
            user.setPersonalEmail(null);

            // Step 2: HANDLE ROLES - Assign ADMIN role
            log.debug("Handling admin user roles");
            String roleName = "ADMIN";

            // Create role in Keycloak if it doesn't exist
            KeycloakRoleDto keycloakRole = keycloakAdminService.getRoleByName(roleName);
            String keycloakRoleId;
            if (keycloakRole == null) {
                log.debug("Creating role in Keycloak: {}", roleName);
                keycloakRoleId = keycloakAdminService.createRoleInKeycloak(roleName);
            } else {
                keycloakRoleId = keycloakRole.getId();
            }

            // Assign role to user in Keycloak
            log.debug("Assigning admin role to user in Keycloak");
            keycloakAdminService.assignRoleToUser(keycloakUserId, keycloakRoleId, roleName);

            // Create or get role in database
            Role dbRole;
            if (roleRepository.existsByName(roleName)) {
                dbRole = roleRepository.findByName(roleName).get();
            } else {
                Role newRole = new Role();
                newRole.setName(roleName);
                dbRole = roleRepository.save(newRole);
            }
            user.getRoles().add(dbRole);

            // Save user to database
            user = userRepository.save(user);
            log.info("Admin user created in IAM database with ID: {}", user.getId());

            // Step 4: AUTO-LOGIN - Authenticate user with Keycloak
            log.debug("Auto-logging in admin user via Keycloak");
            return login(userRegisterDto.getEmail(), userRegisterDto.getPassword());

        } catch (Exception e) {
            log.error("Error creating admin user in database: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "registerAdmin",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<LoginResponse> loginAdmin(LoginRequest request) {
        try {
            if (request == null
                    || ObjectUtils.isEmpty(request.getEmail())
                    || ObjectUtils.isEmpty(request.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            log.info("Admin login attempt for user: {}", request.getEmail());

            // Step 1: Authenticate with Keycloak using Direct Access Grant
            Map<String, Object> tokenResponse =
                    authenticateWithKeycloak(request.getEmail(), request.getPassword());

            if (tokenResponse == null || !tokenResponse.containsKey("access_token")) {
                log.warn("Keycloak authentication failed for admin user: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            String accessToken = (String) tokenResponse.get("access_token");
            String refreshToken = (String) tokenResponse.get("refresh_token");
            Long expiresIn = ((Number) tokenResponse.getOrDefault("expires_in", 300L)).longValue();

            log.debug("Keycloak authentication successful for admin user: {}", request.getEmail());

            // Step 2: Validate token and sync user to database
            return validateAndSyncAdminUser(accessToken, refreshToken, expiresIn);

        } catch (UnauthorizedException e) {
            // Business logic exception - return 401 without triggering circuit breaker
            log.error("Unauthorized admin login attempt: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (Exception e) {
            // Service-level exception - let circuit breaker handle it
            log.error("Error during admin login: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "loginAdmin",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    /**
     * Validate JWT token and sync admin user to IAM database Returns the same full LoginResponse as
     * the login endpoint with user data, org, and role information.
     */
    private ResponseEntity<LoginResponse> validateAndSyncAdminUser(
            String accessToken, String refreshToken, Long expiresIn) {
        try {
            log.debug("Validating and syncing admin user from Keycloak token");

            // Step 1: Extract user data from JWT claims
            var userDto = keycloakUserSyncService.extractUserFromToken(accessToken);
            if (userDto == null) {
                log.error("Failed to extract user data from Keycloak token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            // Step 2: Extract roles from JWT
            Set<String> roles = keycloakUserSyncService.extractRolesFromToken(accessToken);
            log.debug("Extracted roles from Keycloak token: {}", roles);

            // Step 3: Sync user to IAM database (lazy-load on first login)
            Long userId = keycloakUserSyncService.syncUserFromKeycloak(userDto, roles);
            log.info(
                    "Admin user synced to IAM database: userId={}, email={}", userId, userDto.getEmail());

            // Step 4: Load user and organization from database
            User syncedUser =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found after sync"));
            Long orgId =
                    syncedUser.getOrganization() != null ? syncedUser.getOrganization().getId() : null;

            // Get the primary application role (first non-system role, or ADMIN/USER based
            // on what's in DB)
            String primaryRole = "ROLE_USER";
            if (!syncedUser.getRoles().isEmpty()) {
                primaryRole =
                        syncedUser.getRoles().stream()
                                .map(role -> "ROLE_" + role.getName())
                                .filter(
                                        role ->
                                                !role.contains("offline")
                                                        && !role.contains("default-roles")
                                                        && !role.contains("uma_"))
                                .findFirst()
                                .orElse("ROLE_USER");
            }
            log.debug(
                    "Admin user org association: userId={}, orgId={}, primaryRole={}",
                    userId,
                    orgId,
                    primaryRole);

            // Step 5: Build response - same format as other login endpoints
            LoginResponse response =
                    LoginResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken != null ? refreshToken : accessToken)
                            .tokenType("Bearer")
                            .expiresIn(expiresIn)
                            .email(userDto.getEmail())
                            .phone(syncedUser.getPhone())
                            .name(userDto.getFirstName() + " " + userDto.getLastName())
                            .userId(userId)
                            .orgId(orgId)
                            .role(primaryRole)
                            .build();

            log.info(
                    "Keycloak admin authentication completed successfully for user: {}", userDto.getEmail());
            return ResponseEntity.ok(response);

        } catch (UnauthorizedException e) {
            // Business logic exception - return 401 without triggering circuit breaker
            log.error("Unauthorized token validation: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
        } catch (Exception e) {
            // Service-level exception - let circuit breaker handle it
            log.error("Error validating and syncing admin user: {}", e.getMessage(), e);
            throw new ServiceLevelException(
                    "KeycloakAuthenticationService",
                    e.getLocalizedMessage(),
                    "validateAndSyncAdminUser",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    private ResponseEntity<?> handleLoginForApplicantUser(String personalEmail, String password) {
        try {
            if (personalEmail == null
                    || personalEmail.isEmpty()
                    || password == null
                    || password.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            // Step 1: Authenticate with Keycloak using Direct Access Grant
            Map<String, Object> tokenResponse = authenticateWithKeycloak(personalEmail, password);

            if (tokenResponse == null || !tokenResponse.containsKey("access_token")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            String accessToken = (String) tokenResponse.get("access_token");
            String refreshToken = (String) tokenResponse.get("refresh_token");
            long expiresIn = ((Number) tokenResponse.getOrDefault("expires_in", 300L)).longValue();

            return validateAndSyncApplicantUser(accessToken, refreshToken, expiresIn);
        } catch (Exception e) {
            log.error("Error during auto-login for applicant: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Auto-login failed: " + e.getMessage()));
        }
    }

    private ResponseEntity<LoginResponse> validateAndSyncApplicantUser(
            String accessToken, String refreshToken, Long expiresIn) {
        try {
            var userDto = keycloakUserSyncService.extractUserFromToken(accessToken);
            if (userDto == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.builder().build());
            }

            // Step 3: Extract roles from JWT
            Set<String> roles = keycloakUserSyncService.extractRolesFromToken(accessToken);

            // Step 4: Sync user to IAM database (lazy-load on first login)
            Long userId = keycloakUserSyncService.syncApplicantUserFromKeycloak(userDto, roles);

            // Step 5: Load user and organization from database
            User syncedUser =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found after sync"));

            // Get the primary application role (first non-system role, or ADMIN/USER based
            // on what's in DB)
            String primaryRole = "ROLE_USER";
            if (!syncedUser.getRoles().isEmpty()) {
                primaryRole =
                        syncedUser.getRoles().stream()
                                .map(role -> "ROLE_" + role.getName())
                                .filter(
                                        role ->
                                                !role.contains("offline")
                                                        && !role.contains("default-roles")
                                                        && !role.contains("uma_"))
                                .findFirst()
                                .orElse("ROLE_USER");
            }
            // Step 6: Build response
            LoginResponse response =
                    LoginResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken != null ? refreshToken : accessToken)
                            .tokenType("Bearer")
                            .expiresIn(expiresIn)
                            .email(userDto.getEmail())
                            .phone(syncedUser.getPhone())
                            .name(userDto.getFirstName() + " " + userDto.getLastName())
                            .userId(userId)
                            .role(primaryRole)
                            .build();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error validating and syncing applicant user: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(LoginResponse.builder().build());
        }
    }

    private void handleHRApplicantCreation(ApplicantRegisterDto userRegisterDto, Long userId) {
        try {
            Map<String, Object> payload = new HashMap<>();

            payload.put("applicantFirstName", userRegisterDto.getFirstName());
            payload.put("applicantLastName", userRegisterDto.getLastName());
            payload.put("applicantEmail", userRegisterDto.getPersonalEmail());
            payload.put("applicantPhone", userRegisterDto.getPhone());
            payload.put("applicantAddress", userRegisterDto.getAddress());
            payload.put("applicantCity", userRegisterDto.getCity());
            payload.put("applicantState", userRegisterDto.getState());
            payload.put("applicantPinCode", userRegisterDto.getPincode());
            payload.put("applicantCountry", userRegisterDto.getCountry());
            payload.put("applicantAge", userRegisterDto.getAge());
            payload.put("applicantDateOfBirth", userRegisterDto.getDateOfBirth());
            payload.put(
                    "applicantGender",
                    userRegisterDto.getGender().equals(Gender.MALE)
                            ? 'M'
                            : userRegisterDto.getGender().equals(Gender.FEMALE) ? 'F' : 'O');
            payload.put("userId", userId);

            Map<String, String> headers = commonUtils.buildJsonHeaders(null);
            UriComponentsBuilder builder =
                    UriComponentsBuilder.fromUriString(hr.getHrApplicantsWithoutDocuments());
            ResponseEntity<String> response =
                    restService.iamRestCall(builder.toUriString(), payload, headers, HttpMethod.POST, userId);
            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("HR applicant record created successfully for userId: {}", userId);
            } else {
                log.warn(
                        "HR applicant creation returned status: {} for userId: {}",
                        response.getStatusCode(),
                        userId);
            }
        } catch (Exception e) {
            log.warn("Failed to initialize HR applicant record: {}", e.getMessage());
            // Non-blocking - registration continues even if HR init fails
        }
    }
}
