package com.nexus.iam.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.nexus.iam.annotation.LogActivity;
import com.nexus.iam.dto.AdminRegisterDto;
import com.nexus.iam.dto.ApplicantRegisterDto;
import com.nexus.iam.dto.DecryptTokenRequest;
import com.nexus.iam.dto.ForgotPasswordRequest;
import com.nexus.iam.dto.LoginRequest;
import com.nexus.iam.dto.OtpRequestResult;
import com.nexus.iam.dto.ResetPasswordRequest;
import com.nexus.iam.dto.LoginResponse;
import com.nexus.iam.dto.RefreshTokenRequest;
import com.nexus.iam.dto.UserRegisterDto;
import com.nexus.iam.service.interfaces.KeycloakAuthenticationService;
import com.nexus.iam.service.interfaces.PasswordResetService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Unified Authentication Controller
 *
 * <p>KEYCLOAK ONLY: All authentication, registration, refresh, token verification and decryption
 * are delegated to {@link KeycloakAuthenticationService}. Tokens are issued and validated by
 * Keycloak; the IAM service does not mint or validate any local/custom JWT.
 */
@Slf4j
@RestController
@RequestMapping("/iam/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UnifiedAuthController {

  private final KeycloakAuthenticationService keycloakAuthenticationService;

  private final PasswordResetService passwordResetService;

  /**
   * Login Endpoint Authenticates via Keycloak Direct Access Grant and returns Keycloak tokens.
   */
  @LogActivity("Login")
  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
    if (ObjectUtils.isEmpty(loginRequest)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Login request cannot be empty"));
    }
    log.debug("Using Keycloak authentication");
    return keycloakAuthenticationService.login(
        loginRequest.getEmail(), loginRequest.getPassword());
  }

  /**
   * Register Endpoint (Multipart Form Data) Registers user in Keycloak via Keycloak Admin API.
   */
  @LogActivity("Register from Form")
  @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<?> registerFromForm(
      @RequestPart(name = "dto", required = true) UserRegisterDto userRegisterDto,
      @RequestPart(name = "profilePicture", required = false) MultipartFile profilePhoto) {
    log.debug("Using Keycloak registration");
    return keycloakAuthenticationService.register(userRegisterDto, profilePhoto);
  }

  /**
   * Register Endpoint (JSON) Registers user in Keycloak via Keycloak Admin API.
   */
  @LogActivity("Register from Json")
  @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> registerFromJson(@RequestBody UserRegisterDto userRegisterDto) {
    log.debug("Using Keycloak registration");
    return keycloakAuthenticationService.register(userRegisterDto);
  }

  /**
   * Refresh Token Endpoint Refreshes access token via Keycloak token endpoint.
   */
  @LogActivity("Refresh Token")
  @PostMapping("/refresh")
  public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest refreshTokenRequest) {
    log.debug("Using Keycloak token refresh");
    return keycloakAuthenticationService.refreshToken(refreshTokenRequest.getRefreshToken());
  }

  /**
   * Verify Token Endpoint Verifies the validity of a Keycloak JWT token.
   */
  @LogActivity("Token Verification Attempt")
  @PostMapping("/verify")
  public ResponseEntity<?> verifyToken(@RequestBody Map<String, String> token) {
    if (ObjectUtils.isEmpty(token) || !token.containsKey("token")) {
      log.warn("Verify token attempt with missing token");
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "Token is required"));
    }

    try {
      log.debug("Verifying Keycloak token");
      Map<String, String> result = keycloakAuthenticationService.verifyToken(token.get("token"));
      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("Token verification failed: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "Token verification failed: " + e.getMessage()));
    }
  }

  /**
   * Decrypt Token Endpoint Extracts claims from a Keycloak JWT token.
   */
  @LogActivity("Token Decryption Attempt")
  @PostMapping("/decrypt")
  public ResponseEntity<?> decryptToken(@RequestBody DecryptTokenRequest request) {
    if (ObjectUtils.isEmpty(request) || ObjectUtils.isEmpty(request.getToken())) {
      log.warn("Decrypt token attempt with missing token");
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "Token is required"));
    }

    try {
      log.debug("Decrypting Keycloak token");
      Map<String, Object> decryptedToken = keycloakAuthenticationService.decryptToken(request.getToken());
      return ResponseEntity.ok(decryptedToken);
    } catch (Exception e) {
      log.error("Token decryption failed: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "Token decryption failed: " + e.getMessage()));
    }
  }

  @LogActivity("Register Applicant")
  @PostMapping(value = "/register/applicant", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<?> registerApplicant(
      @RequestPart(name = "dto") ApplicantRegisterDto userRegisterDto,
      @RequestPart(name = "profilePicture", required = false) MultipartFile profilePicture) {
    return keycloakAuthenticationService.registerApplicant(userRegisterDto, profilePicture);
  }

  @LogActivity("Login Applicant")
  @PostMapping(value = "/login/applicant")
  public ResponseEntity<?> loginApplicant(@RequestBody LoginRequest.ApplicantLoginRequest request) {
    return keycloakAuthenticationService.loginApplicant(request);
  }

  @LogActivity("Refresh Applicant Token")
  @PostMapping(value = "/refresh/applicant")
  public ResponseEntity<?> refreshApplicantToken(@RequestBody RefreshTokenRequest request) {
    return keycloakAuthenticationService.refreshApplicantToken(request);
  }

  @LogActivity("Register Admin")
  @PostMapping(value = "/register/admin")
  public ResponseEntity<?> registerAdmin(@RequestBody AdminRegisterDto userRegisterDto) {
    return keycloakAuthenticationService.registerAdmin(userRegisterDto);
  }

  @LogActivity("Login Admin")
  @PostMapping(value = "/login/admin")
  public ResponseEntity<?> loginAdmin(@RequestBody LoginRequest request) {
    return keycloakAuthenticationService.loginAdmin(request);
  }

  @LogActivity("Forgot Password")
  @PostMapping("/forgot-password")
  public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
    try {
      OtpRequestResult result =
          passwordResetService.requestOtp(request.getEmail(), request.getUserId());
      Map<String, Object> body = new HashMap<>();
      if (result.isRequiresSelection()) {
        body.put("requiresSelection", true);
        body.put(
            "message", "Multiple accounts use this email. Please choose the account to reset.");
        body.put("candidates", result.getCandidates());
      } else {
        body.put("message", "An OTP has been sent to the email address on file.");
      }
      return ResponseEntity.ok(body);
    } catch (IllegalArgumentException e) {
      String message = e.getMessage() != null ? e.getMessage() : "Unable to process this request.";
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", message));
    } catch (Exception e) {
      log.error("Forgot password failed: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "Unable to process password reset. Please try again."));
    }
  }

  @LogActivity("Reset Password")
  @PostMapping("/reset-password")
  public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
    try {
      String password = request.getPassword();
      if (password == null || password.isBlank()) {
        password = request.getConfirmPassword();
      }
      passwordResetService.resetPassword(request.getEmail(), request.getOtp(), password);
      return ResponseEntity.ok(Map.of("message", "Password has been reset successfully."));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      log.error("Reset password failed: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Reset password failed"));
    }
  }
}
