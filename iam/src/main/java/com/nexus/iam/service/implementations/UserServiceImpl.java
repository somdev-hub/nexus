package com.nexus.iam.service.implementations;

import com.nexus.iam.config.CacheConfig;
import com.nexus.iam.dto.*;
import com.nexus.iam.entities.Department;
import com.nexus.iam.entities.Organization;
import com.nexus.iam.entities.Role;
import com.nexus.iam.entities.User;
import com.nexus.iam.exception.ResourceNotFoundException;
import com.nexus.iam.exception.ServiceLevelException;
import com.nexus.iam.properties.DmsWebConstants;
import com.nexus.iam.properties.HrWebConstants;
import com.nexus.iam.repository.DepartmentRepository;
import com.nexus.iam.repository.OrganizationRepository;
import com.nexus.iam.repository.RoleRepository;
import com.nexus.iam.repository.UserRepository;
import com.nexus.iam.service.interfaces.KeycloakAdminService;
import com.nexus.iam.service.interfaces.KeycloakAuthenticationService;
import com.nexus.iam.service.interfaces.UserService;
import com.nexus.iam.utils.RestService;
import com.nexus.iam.utils.WebConstants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.sql.Timestamp;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final ModelMapper modelMapper;

    private final OrganizationRepository organizationRepository;

    private final RoleRepository roleRepository;

    private final WebConstants webConstants;
    private final DmsWebConstants dms;
    private final HrWebConstants hr;

    private final RestService restService;

    private final DepartmentRepository departmentRepository;

    private final KeycloakAuthenticationService keycloakAuthenticationService;

    private final KeycloakAdminService keycloakAdminService;

    @Override
    public ResponseEntity<?> getUserById(Long userId) {
        try {
            User user =
                    userRepository
                            .findById(userId)
                            .orElseThrow(
                                    () -> {
                                        throw new ResourceNotFoundException("User", "id", userId);
                                    });
            UserRegisterDto userDto = modelMapper.map(user, UserRegisterDto.class);
            return ResponseEntity.ok(userDto);

        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "getUserById",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> updateUser(UserRegisterDto userDto, Long userId) {
        try {
            User existingUser =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

            if (!ObjectUtils.isEmpty(userDto.getName())) {
                existingUser.setName(userDto.getName());
            }
            if (!ObjectUtils.isEmpty(userDto.getEmail())) {
                existingUser.setEmail(userDto.getEmail());
            }
            if (!ObjectUtils.isEmpty(userDto.getAddress())) {
                existingUser.setAddress(userDto.getAddress());
            }
            if (!ObjectUtils.isEmpty(userDto.getPhone())) {
                existingUser.setPhone(userDto.getPhone());
            }

            // Update role if provided in the DTO
            if (!ObjectUtils.isEmpty(userDto.getRole())) {
                // Clear existing roles and add the new role
                existingUser.getRoles().clear();
                existingUser
                        .getRoles()
                        .add(
                                roleRepository
                                        .findByName(userDto.getRole())
                                        .orElseThrow(
                                                () -> new ResourceNotFoundException("Role", "name", userDto.getRole())));
            }

            userRepository.save(existingUser);
            UserRegisterDto updatedUserDto = modelMapper.map(existingUser, UserRegisterDto.class);
            return ResponseEntity.ok(updatedUserDto);

        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "updateUser",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    @CacheEvict(value = CacheConfig.EMPLOYEE_DETAILS_CACHE, key = "#userId")
    @Override
    public ResponseEntity<?> updateUserProfile(UpdateUserProfileDto userDto, Long userId) {
        try {
            User existingUser =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

            if (userDto.getName() != null) {
                existingUser.setName(userDto.getName());
            }
            if (userDto.getPhone() != null) {
                existingUser.setPhone(userDto.getPhone().isBlank() ? null : userDto.getPhone());
            }
            if (userDto.getAddress() != null) {
                existingUser.setAddress(userDto.getAddress());
            }
            if (userDto.getPersonalEmail() != null) {
                existingUser.setPersonalEmail(
                        userDto.getPersonalEmail().isBlank() ? null : userDto.getPersonalEmail());
            }
            if (userDto.getGender() != null) {
                existingUser.setGender(userDto.getGender());
            }
            if (userDto.getDateOfBirth() != null) {
                existingUser.setDateOfBirth(userDto.getDateOfBirth());
            }

            User savedUser = userRepository.save(existingUser);
            return ResponseEntity.ok(modelMapper.map(savedUser, UserDetailsDto.class));
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "updateUserProfile",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause() == null ? null : e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> changePassword(ChangePasswordDto passwordDto, Long userId) {
        if (passwordDto == null
                || ObjectUtils.isEmpty(passwordDto.getCurrentPassword())
                || ObjectUtils.isEmpty(passwordDto.getNewPassword())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Current and new passwords are required"));
        }
        if (passwordDto.getNewPassword().length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Password must be at least 8 characters"));
        }

        try {
            User user =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
            if (!ObjectUtils.isEmpty(user.getKeycloakId())) {
                if (keycloakAuthenticationService.authenticateWithKeycloak(
                        user.getUsername(), passwordDto.getCurrentPassword())
                        == null) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("message", "Current password is incorrect"));
                }
                keycloakAdminService.setUserPassword(user.getKeycloakId(), passwordDto.getNewPassword());
            }
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "changePassword",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause() == null ? null : e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseEntity<?> deleteUser(Long userId) {
        try {
            User user =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

            // Clear department head relationships
            if (user.getHeadedDepartments() != null && !user.getHeadedDepartments().isEmpty()) {
                for (Department dept : new ArrayList<>(user.getHeadedDepartments())) {
                    dept.setDepartmentHead(null);
                    departmentRepository.save(dept);
                }
                user.getHeadedDepartments().clear();
            }

            // Remove user from all department members
            if (user.getMemberOfDepartments() != null && !user.getMemberOfDepartments().isEmpty()) {
                for (Department dept : new ArrayList<>(user.getMemberOfDepartments())) {
                    dept.removeMember(user);
                    departmentRepository.save(dept);
                }
                user.getMemberOfDepartments().clear();
            }

            // Clear roles
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                user.getRoles().clear();
            }

            userRepository.delete(user);
            return ResponseEntity.ok("User deleted successfully");
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "deleteUser",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause() != null ? e.getCause().toString() : null,
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> getAllUsers(int page, int size) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllUsers'");
    }

    @Override
    public ResponseEntity<?> getAllEmployees(Long orgId, Integer page, Integer pageOffset) {
        try {
            // Validate pagination parameters
            if (page < 0) {
                page = 0;
            }
            if (pageOffset <= 0) {
                pageOffset = 10; // Default page size
            }

            // Create Pageable object with page number and page size
            Pageable pageable = PageRequest.of(page, pageOffset);

            // Fetch paginated users by organization ID
            var usersPage = userRepository.findByOrgId(orgId, pageable);

            // Map User entities to UserRegisterDto
            var userDtos = usersPage.map(user -> modelMapper.map(user, UserProfileDto.class));

            return ResponseEntity.ok(userDtos);
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "getAllEmployees",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> getChatContacts(Long orgId) {
        try {
            var users =
                    userRepository.findByOrgId(orgId, org.springframework.data.domain.PageRequest.of(0, 200));
            List<UserDetailsDto> dtos =
                    users.stream()
                            .map(
                                    u -> {
                                        UserDetailsDto dto = modelMapper.map(u, UserDetailsDto.class);
                                        dto.setId(u.getId());
                                        if (u.getOrganization() != null) {
                                            dto.setOrgId(u.getOrganization().getId());
                                            dto.setOrgName(u.getOrganization().getOrgName());
                                            dto.setOrgType(u.getOrganization().getOrgType().toString());
                                        }
                                        dto.setRole(
                                                u.getRoles().stream()
                                                        .findFirst()
                                                        .map(com.nexus.iam.entities.Role::getName)
                                                        .orElse("USER"));
                                        return dto;
                                    })
                            .toList();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "getChatContacts",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause() != null ? e.getCause().toString() : null,
                    e.getMessage());
        }
    }

    @CacheEvict(value = CacheConfig.EMPLOYEE_DETAILS_CACHE, key = "#userId")
    @Override
    public ResponseEntity<?> updateProfilePhoto(MultipartFile file, Long userId) {
        ResponseEntity<?> response = null;
        try {
            User user =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
            if (!ObjectUtils.isEmpty(file)) {
                UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(dms.getDmsUploadCommon());

                Map<String, Object> dto = new HashMap<>();
                dto.put("userId", userId);
                dto.put("fileName", user.getId() + "_profile_photo");
                dto.put("remarks", "Profile Photo Upload");
                dto.put("documentType", "PROFILE_IMAGE");

                Map<String, Object> payload = new HashMap<>();
                payload.put("dto", dto);
                payload.put("file", file);

                Map<String, String> headers = new HashMap<>();
                Map<String, Object> tokenResponse =
                        keycloakAuthenticationService.authenticateWithKeycloak(
                                webConstants.getGenericUserId(), webConstants.getGenericPassword());
                headers.put(HttpHeaders.AUTHORIZATION, "Bearer " + (String) tokenResponse.get("access_token"));
                headers.put(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE);

                ResponseEntity<String> dmsResponse =
                        restService.iamRestCall(
                                builder.toUriString(), payload, headers, HttpMethod.POST, userId);

                if (dmsResponse.getStatusCode().is2xxSuccessful()) {
                    Map<String, Object> respBody = restService.parseJsonResponse(dmsResponse.getBody());
                    if (respBody != null && respBody.containsKey("documentUrl")) {
                        user.setProfilePhoto(respBody.get("documentUrl").toString());
                        userRepository.save(user);

                        response =
                                ResponseEntity.ok(
                                        Map.of(
                                                "avatar",
                                                user.getProfilePhoto(),
                                                "message",
                                                "Profile photo updated successfully"));
                    } else {
                        response =
                                new ResponseEntity<>(
                                        "Failed to retrieve document URL from DMS response",
                                        HttpStatus.INTERNAL_SERVER_ERROR);
                    }
                } else {
                    response =
                            new ResponseEntity<>(
                                    "Failed to upload profile photo to DMS: " + dmsResponse.getBody(),
                                    HttpStatus.INTERNAL_SERVER_ERROR);
                }
            }
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "updateProfilePhoto",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }

        return response;
    }

    @Override
    public ResponseEntity<?> getUserDetails(Long userId) {
        if (ObjectUtils.isEmpty(userId)) {
            throw new ServiceLevelException(
                    "UserService",
                    "User ID is required",
                    "getUserDetails",
                    new Timestamp(System.currentTimeMillis()),
                    null,
                    "User ID is null or empty");
        }
        try {
            User user =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
            UserDetailsDto userDto = modelMapper.map(user, UserDetailsDto.class);
            // Manually set organization fields (ModelMapper doesn't map nested properties by default)
            if (user.getOrganization() != null) {
                userDto.setOrgId(user.getOrganization().getId());
                userDto.setOrgName(user.getOrganization().getOrgName());
                userDto.setOrgType(
                        user.getOrganization().getOrgType() != null
                                ? user.getOrganization().getOrgType().name()
                                : null);
            }
            // Manually set role
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                userDto.setRole(user.getRoles().iterator().next().getName());
            }
            // Manually set department
            if (user.getHeadedDepartments() != null && !user.getHeadedDepartments().isEmpty()) {
                userDto.setDepartment(user.getHeadedDepartments().get(0).getDepartmentName());
            } else if (user.getMemberOfDepartments() != null
                    && !user.getMemberOfDepartments().isEmpty()) {
                userDto.setDepartment(user.getMemberOfDepartments().get(0).getDepartmentName());
            }
            return ResponseEntity.ok(userDto);
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "getUserDetails",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause() != null ? e.getCause().toString() : "none",
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> getUserByName(String name) {
        if (ObjectUtils.isEmpty(name)) {
            throw new ServiceLevelException(
                    "UserService",
                    "User name is required",
                    "getUserByName",
                    new Timestamp(System.currentTimeMillis()),
                    null,
                    "User name is null or empty");
        }
        try {
            List<User> user = userRepository.findByNameMatch(name);
            if (user.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            List<UserDetailsDto> userDto =
                    user.stream()
                            .map(
                                    u -> {
                                        UserDetailsDto map = modelMapper.map(u, UserDetailsDto.class);
                                        map.setRole(
                                                u.getRoles().stream().findFirst().map(Role::getName).orElse("USER"));
                                        map.setDepartment(
                                                u.getHeadedDepartments().stream()
                                                        .findFirst()
                                                        .map(Department::getDepartmentName)
                                                        .orElse(
                                                                u.getMemberOfDepartments().stream()
                                                                        .findFirst()
                                                                        .map(Department::getDepartmentName)
                                                                        .orElse("N/A")));
                                        if (u.getOrganization() != null) {
                                            map.setOrgId(u.getOrganization().getId());
                                            map.setOrgName(u.getOrganization().getOrgName());
                                            map.setOrgType(
                                                    u.getOrganization().getOrgType() != null
                                                            ? u.getOrganization().getOrgType().name()
                                                            : null);
                                        }
                                        return map;
                                    })
                            .toList();
            return ResponseEntity.ok(userDto);
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "getUserByName",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> searchUsersCrossOrg(String name, String orgType) {
        if (ObjectUtils.isEmpty(name)) {
            throw new ServiceLevelException(
                    "UserService",
                    "User name is required",
                    "searchUsersCrossOrg",
                    new Timestamp(System.currentTimeMillis()),
                    null,
                    "User name is null or empty");
        }
        try {
            List<User> users = userRepository.findByNameMatch(name);
            if (users.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            List<UserDetailsDto> userDto =
                    users.stream()
                            .filter(
                                    u -> {
                                        if (orgType == null || orgType.isBlank()) return true;
                                        // Filter by org type if provided
                                        return u.getOrganization() != null
                                                && orgType.equalsIgnoreCase(u.getOrganization().getOrgType().toString());
                                    })
                            .map(
                                    u -> {
                                        UserDetailsDto map = modelMapper.map(u, UserDetailsDto.class);
                                        map.setRole(
                                                u.getRoles().stream().findFirst().map(Role::getName).orElse("USER"));
                                        map.setDepartment(
                                                u.getHeadedDepartments().stream()
                                                        .findFirst()
                                                        .map(Department::getDepartmentName)
                                                        .orElse(
                                                                u.getMemberOfDepartments().stream()
                                                                        .findFirst()
                                                                        .map(Department::getDepartmentName)
                                                                        .orElse("N/A")));
                                        // Add org info
                                        if (u.getOrganization() != null) {
                                            map.setOrgId(u.getOrganization().getId());
                                            map.setOrgName(u.getOrganization().getOrgName());
                                            map.setOrgType(u.getOrganization().getOrgType().toString());
                                        }
                                        return map;
                                    })
                            .toList();
            return ResponseEntity.ok(userDto);
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "searchUsersCrossOrg",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause().toString(),
                    e.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseEntity<?> createUser(UserProfileDto userDto, MultipartFile[] files) {
        try {
            // NOTE: This method is for Phase 1 (Traditional JWT) user creation
            // Phase 2 (Keycloak) user creation is handled by
            // KeycloakAuthenticationService.register()

            User user = new User();
            user.setName(userDto.getName());
            user.setEmail(userDto.getEmail());
            user.setAddress(userDto.getAddress());
            user.setPersonalEmail(userDto.getPersonalEmail());
            user.setPhone(userDto.getPhone());
            user.setAge(userDto.getAge());
            user.setGender(userDto.getGender());
            user.setDateOfBirth(userDto.getDateOfBirth());
            user.setAge(userDto.getAge());
            user.setNotes(userDto.getNotes());
            user.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            // Set organization
            user.setOrganization(
                    organizationRepository
                            .findById(userDto.getOrgId())
                            .orElseThrow(
                                    () -> new ResourceNotFoundException("Organization", "id", userDto.getOrgId())));

            // Set role - only assign application roles (filtered by KeycloakUserSyncService
            // in Keycloak mode)
            String roleName = !ObjectUtils.isEmpty(userDto.getRole()) ? userDto.getRole() : "USER";
            user.getRoles()
                    .add(
                            roleRepository
                                    .findByName(roleName)
                                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName)));

            if (ObjectUtils.isEmpty(userDto.getDeptId())) {
                throw new ServiceLevelException(
                        "UserService",
                        "Department ID is required",
                        "createUser",
                        new Timestamp(System.currentTimeMillis()),
                        null,
                        "Department ID is null or empty");
            }

            // Generate a random password for Keycloak user creation
            String generatedPassword = generateRandomPassword();

            // Set default user status
            user.setEnabled(true);
            user.setAccountNonExpired(true);
            user.setAccountNonLocked(true);
            user.setCredentialsNonExpired(true);

            // Save user to repository
            userRepository.save(user);

            // Set department membership
            Department department =
                    departmentRepository
                            .findById(userDto.getDeptId())
                            .orElseThrow(
                                    () -> new ResourceNotFoundException("Department", "id", userDto.getDeptId()));
            if (userDto.isDeptHead()) {
                department.addDepartmentHead(user);
            } else {
                department.addMember(user);
            }

            // Prepare HR payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("employeeId", user.getId());
            payload.put("fullName", user.getName());
            payload.put("email", user.getEmail());
            payload.put("orgId", user.getOrganization().getId());
            payload.put("orgName", user.getOrganization().getOrgName());
            payload.put("department", department.getDepartmentName());
            payload.put("title", userDto.getTitle());
            payload.put("remarks", userDto.getRemarks());
            payload.put("timestamp", userDto.getEffectiveFrom());
            payload.put("personalEmail", userDto.getPersonalEmail());
            payload.put("compensation", userDto.getCompensation());
            payload.put("employeeName", userDto.getName());
            payload.put("employeeEmail", userDto.getEmail());
            payload.put("employeePersonalEmail", userDto.getPersonalEmail());
            payload.put("gender", user.getGender() != null ? user.getGender().name() : "M");

            // Upload documents to DMS
            if (!ObjectUtils.isEmpty(files)) {
                List<Map<String, String>> hrDocumentsPayload = new ArrayList<>();
                UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(dms.getDmsUploadOrg());
                Arrays.stream(files)
                        .forEach(
                                file -> {
                                    try {
                                        Map<String, Object> dto = new HashMap<>();
                                        dto.put("userId", user.getId());
                                        if (file.getOriginalFilename().contains("profile_pic")) {
                                            dto.put("fileName", user.getId() + "_profile_photo");
                                        } else {
                                            dto.put("fileName", user.getId() + "_hr_doc" + file.getOriginalFilename());
                                        }
                                        dto.put("remarks", "HR Doc Upload");
                                        dto.put("documentType", "OTHER_HR_DOCUMENTS");

                                        Map<String, Object> docPayload = new HashMap<>();
                                        docPayload.put("dto", dto);
                                        docPayload.put("file", file);

                                        // Get authentication token for DMS call
                                        // Uses generic user credentials for inter-service communication
                                        Map<String, String> headers = new HashMap<>();
                                        LoginResponse loginResponse =
                                                keycloakAuthenticationService
                                                        .login(
                                                                webConstants.getGenericUserId(), webConstants.getGenericPassword())
                                                        .getBody();
                                        headers.put(
                                                HttpHeaders.AUTHORIZATION, "Bearer " + loginResponse.getAccessToken());
                                        // Do NOT set Content-Type header - RestClient will automatically set it to
                                        // multipart/form-data

                                        ResponseEntity<String> response =
                                                restService.iamRestCall(
                                                        builder.toUriString(),
                                                        docPayload,
                                                        headers,
                                                        HttpMethod.POST,
                                                        user.getId());

                                        if (response.getStatusCode().is2xxSuccessful()) {
                                            Map<String, Object> respBody =
                                                    restService.parseJsonResponse(response.getBody());
                                            if (respBody != null && respBody.containsKey("documentUrl")) {
                                                String documentUrl = respBody.get("documentUrl").toString();
                                                if (file.getOriginalFilename().contains("profile_photo")) {
                                                    user.setProfilePhoto(documentUrl);
                                                    userRepository.save(user);
                                                } else {
                                                    Map<String, String> docInfo = new HashMap<>();
                                                    docInfo.put("documentName", file.getOriginalFilename());
                                                    docInfo.put("hrDocumentType", "OTHER_HR_DOCUMENTS");
                                                    docInfo.put("documentUrl", documentUrl);
                                                    hrDocumentsPayload.add(docInfo);
                                                }
                                            } else {
                                                throw new ServiceLevelException(
                                                        "UserService",
                                                        "Failed to retrieve document URL from DMS response for user ID: "
                                                                + user.getId(),
                                                        "createUser",
                                                        new Timestamp(System.currentTimeMillis()),
                                                        null,
                                                        "DMS response missing documentUrl");
                                            }
                                        } else {
                                            throw new ServiceLevelException(
                                                    "UserService",
                                                    "Failed to upload HR document to DMS for user ID: "
                                                            + user.getId()
                                                            + ". Response: "
                                                            + response.getBody(),
                                                    "createUser",
                                                    new Timestamp(System.currentTimeMillis()),
                                                    null,
                                                    "DMS upload failed with status: " + response.getStatusCode());
                                        }
                                    } catch (Exception e) {
                                        throw new ServiceLevelException(
                                                "UserService",
                                                "Failed to upload HR document for user ID: " + user.getId(),
                                                "createUser",
                                                new Timestamp(System.currentTimeMillis()),
                                                e.getCause() != null ? e.getCause().toString() : null,
                                                e.getMessage());
                                    }
                                });

                payload.put("hrDocuments", hrDocumentsPayload);
            }

            // Call HR service to initialize employee record
            Map<String, String> headers = new HashMap<>();
            LoginResponse loginResponse =
                    keycloakAuthenticationService
                            .login(webConstants.getGenericUserId(), webConstants.getGenericPassword())
                            .getBody();
            headers.put(HttpHeaders.AUTHORIZATION, "Bearer " + loginResponse.getAccessToken());
            headers.put(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(hr.getHrEmployeeInit());
            ResponseEntity<String> hrResponse =
                    restService.iamRestCall(
                            builder.toUriString(), payload, headers, HttpMethod.POST, user.getId());

            Map<String, Object> response = new HashMap<>();
            if (hrResponse.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> respBody = restService.parseJsonResponse(hrResponse.getBody());
                if (respBody != null) {
                    response.put("email", user.getEmail());
                    response.put("userId", user.getId().toString());
                    response.put("password", generatedPassword);
                    response.put("joiningLetter", respBody.getOrDefault("joiningLetterUrl", "").toString());
                    response.put("letterOfIntent", respBody.getOrDefault("letterOfIntentUrl", "").toString());
                    response.put(
                            "compensationCard", respBody.getOrDefault("compensationCardUrl", "").toString());
                }
            } else {
                throw new ServiceLevelException(
                        "UserService",
                        "Failed to initialize HR data for user ID: "
                                + user.getId()
                                + ". Response: "
                                + hrResponse.getBody(),
                        "createUser",
                        new Timestamp(System.currentTimeMillis()),
                        null,
                        "HR initialization failed with status: " + hrResponse.getStatusCode());
            }

            // Return email and password for Phase 1 (traditional JWT)
            // Phase 2 (Keycloak) returns full LoginResponse with tokens
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "createUser",
                    new Timestamp(System.currentTimeMillis()),
                    null,
                    e.getMessage());
        }
    }

    /**
     * Generates a random password with mixed case letters, numbers and special characters
     *
     * @return generated password
     */
    private String generateRandomPassword() {
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String specialChars = "!@#$%^&*";
        String allChars = uppercase + lowercase + digits + specialChars;

        StringBuilder password = new StringBuilder();
        java.util.Random random = new java.util.Random();

        // Ensure at least one character from each category
        password.append(uppercase.charAt(random.nextInt(uppercase.length())));
        password.append(lowercase.charAt(random.nextInt(lowercase.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(specialChars.charAt(random.nextInt(specialChars.length())));

        // Fill remaining characters randomly
        for (int i = 4; i < 12; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Shuffle the password
        String[] passwordArray = password.toString().split("");
        for (int i = passwordArray.length - 1; i > 0; i--) {
            int randomIndex = random.nextInt(i + 1);
            String temp = passwordArray[i];
            passwordArray[i] = passwordArray[randomIndex];
            passwordArray[randomIndex] = temp;
        }

        return String.join("", passwordArray);
    }

    @Override
    public ResponseEntity<?> validateUserOrganizationAccess(Long userId, Long organizationId) {
        if (ObjectUtils.isEmpty(userId)) {
            throw new ServiceLevelException(
                    "UserService",
                    "User ID is required",
                    "validateUserOrganizationAccess",
                    new Timestamp(System.currentTimeMillis()),
                    null,
                    "User ID is null or empty");
        }
        if (ObjectUtils.isEmpty(organizationId)) {
            throw new ServiceLevelException(
                    "UserService",
                    "Organization ID is required",
                    "validateUserOrganizationAccess",
                    new Timestamp(System.currentTimeMillis()),
                    null,
                    "Organization ID is null or empty");
        }
        try {
            User user =
                    userRepository
                            .findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

            Organization organization =
                    organizationRepository
                            .findById(organizationId)
                            .orElseThrow(
                                    () -> new ResourceNotFoundException("Organization", "id", organizationId));

            // Check if user belongs to the requested organization
            if (user.getOrganization() == null
                    || !user.getOrganization().getId().equals(organizationId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("User does not have access to organization: " + organizationId);
            }

            // Check if organization is active
            if (!Boolean.TRUE.equals(organization.getIsActive())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Organization is not active: " + organizationId);
            }

            return ResponseEntity.ok().build();
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceLevelException(
                    "UserService",
                    e.getLocalizedMessage(),
                    "validateUserOrganizationAccess",
                    new Timestamp(System.currentTimeMillis()),
                    e.getCause() != null ? e.getCause().toString() : null,
                    e.getMessage());
        }
    }
}
