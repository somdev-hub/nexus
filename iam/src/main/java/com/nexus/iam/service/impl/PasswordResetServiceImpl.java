package com.nexus.iam.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.iam.dto.KeycloakUserDto;
import com.nexus.iam.entities.enums.CommType;
import com.nexus.iam.entities.enums.CommsTriggerPoint;
import com.nexus.iam.kafka.KafkaProducer;
import com.nexus.iam.repository.IamCommsConfigRepository;
import com.nexus.iam.service.KeycloakAdminService;
import com.nexus.iam.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetServiceImpl implements PasswordResetService {

    private final KeycloakAdminService keycloakAdminService;
    private final KafkaProducer kafkaProducer;
    private final IamCommsConfigRepository iamCommsConfigRepository;

    @Value("${password.reset.email.template.name:PASSWORD_RESET_MAIL_EVENT}")
    private String defaultResetEmailTemplateName;

    @Value("${password.reset.email.org.id:1}")
    private Long resetEmailOrgId;

    private static final long OTP_TTL_SECONDS = 10 * 60L;
    private static final String MAIL_TOPIC = "hr-kafka-mail-topic";
    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    private record OtpEntry(String otp, Instant expiresAt) {
    }

    private record CommsConfig(String templateName, CommType commType, List<Map<String, String>> commParams) {
    }

    @Override
    public void requestOtp(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        String normalizedEmail = email.trim().toLowerCase();
        try {
            KeycloakUserDto user = keycloakAdminService.getUserByEmail(normalizedEmail);
            if (user == null || user.getId() == null) {
                log.info("Password reset requested for unknown email: {}", normalizedEmail);
                return;
            }
            String otp = generateOtp();
            otpStore.put(normalizedEmail, new OtpEntry(otp, Instant.now().plusSeconds(OTP_TTL_SECONDS)));
            sendOtpEmail(normalizedEmail, otp);
            log.info("Password reset OTP issued for {}", normalizedEmail);
        } catch (Exception e) {
            log.warn("Failed to process password reset request for {}: {}", normalizedEmail, e.getMessage());
        }
    }

    @Override
    public void resetPassword(String email, String otp, String newPassword) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (otp == null || otp.isBlank()) {
            throw new IllegalArgumentException("OTP is required");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        String normalizedEmail = email.trim().toLowerCase();
        OtpEntry entry = otpStore.get(normalizedEmail);
        if (entry == null || Instant.now().isAfter(entry.expiresAt())) {
            otpStore.remove(normalizedEmail);
            throw new IllegalArgumentException("OTP is invalid or expired");
        }
        if (!entry.otp().equals(otp.trim())) {
            throw new IllegalArgumentException("OTP is invalid or expired");
        }
        KeycloakUserDto user = keycloakAdminService.getUserByEmail(normalizedEmail);
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User not found");
        }
        keycloakAdminService.setUserPassword(user.getId(), newPassword);
        otpStore.remove(normalizedEmail);
        log.info("Password reset completed for {}", normalizedEmail);
    }

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        int value = 100000 + random.nextInt(900000);
        return String.valueOf(value);
    }

    private void sendOtpEmail(String email, String otp) {
        try {
            CommsConfig commsConfig = resolveCommsConfig();

            if (commsConfig.templateName() == null || commsConfig.templateName().isBlank()) {
                log.warn("IAM comms config for trigger point '{}' has no template name; skipping OTP email for {}",
                        CommsTriggerPoint.PASSWORD_RESET_MAIL_EVENT.name(), email);
                return;
            }

            if (commsConfig.commType() != null && commsConfig.commType() != CommType.EMAIL) {
                log.warn("IAM comms config for trigger point '{}' uses unsupported comm type {}; skipping OTP email for {}",
                        CommsTriggerPoint.PASSWORD_RESET_MAIL_EVENT.name(), commsConfig.commType(), email);
                return;
            }

            String uuid = UUID.randomUUID().toString();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, String> templateParams = buildTemplateParams(commsConfig.commParams(), email, otp);
            CommType commType = commsConfig.commType() == null ? CommType.EMAIL : commsConfig.commType();

            Map<String, Object> emailDto = Map.of(
                    "templateName", commsConfig.templateName(),
                    "recipientEmails", List.of(email),
                    "orgId", resetEmailOrgId,
                    "commType", commType.name(),
                    "templateParams", templateParams
            );

            Map<String, Object> kafkaMessage = Map.of(
                    "commsType", "EMAIL",
                    "topic", MAIL_TOPIC,
                    "uuid", uuid,
                    "message", mapper.writeValueAsString(emailDto)
            );

            kafkaProducer.publishMessage(MAIL_TOPIC, "password-reset-otp-key", mapper.writeValueAsString(kafkaMessage));
            log.info("Password reset OTP email queued via Kafka for {} (event '{}', template '{}', orgId {})",
                    email, CommsTriggerPoint.PASSWORD_RESET_MAIL_EVENT.name(), commsConfig.templateName(),
                    resetEmailOrgId);
        } catch (Exception e) {
            log.warn("Failed to queue OTP email via Kafka: {}", e.getMessage());
        }
    }

    /**
     * Resolves the communication configuration for the password reset OTP.
     * <p>
     * Mirrors HR's {@code t_hr_comms_config} approach: the row in
     * {@code iam.t_iam_comms_config} for {@link CommsTriggerPoint#PASSWORD_RESET_MAIL_EVENT}
     * defines the template name, comm type and template params. When no active row
     * exists, the application properties are used as a safe fallback so password
     * reset keeps working before the config row is inserted.
     */
    private CommsConfig resolveCommsConfig() {
        return iamCommsConfigRepository
                .findByCommsTriggerPointAndIsActiveTrue(CommsTriggerPoint.PASSWORD_RESET_MAIL_EVENT.name())
                .map(config -> {
                    log.debug("Using IAM comms config for trigger point '{}' with template '{}'",
                            config.getCommsTriggerPoint(), config.getTemplateName());
                    return new CommsConfig(config.getTemplateName(), config.getCommType(),
                            config.getCommParams());
                })
                .orElseGet(() -> {
                    log.warn("No active IAM comms config found for trigger point '{}'. "
                                    + "Falling back to default template '{}'. Insert a row into "
                                    + "iam.t_iam_comms_config to configure this communication.",
                            CommsTriggerPoint.PASSWORD_RESET_MAIL_EVENT.name(), defaultResetEmailTemplateName);
                    return new CommsConfig(defaultResetEmailTemplateName, CommType.EMAIL, null);
                });
    }

    /**
     * Builds the template params from the config's {@code commParams} JSON array.
     * Each entry uses HR's convention: {@code key} is the dynamic value name and
     * {@code value} is the placeholder name in the template. Supported keys for
     * the password reset flow are {@code otp} and {@code email}; the two params
     * are always included so the template keeps working even when config params
     * are omitted.
     */
    private Map<String, String> buildTemplateParams(List<Map<String, String>> commParams, String email, String otp) {
        Map<String, String> templateParams = new HashMap<>();

        if (commParams != null) {
            for (Map<String, String> entry : commParams) {
                if (entry == null) {
                    continue;
                }
                String key = entry.getOrDefault("key", "");
                String placeholder = entry.getOrDefault("value", key);
                String resolvedValue = resolveParamValue(key, email, otp);
                if (!placeholder.isBlank() && resolvedValue != null) {
                    templateParams.put(placeholder, resolvedValue);
                } else {
                    log.warn("Ignoring unsupported IAM comm param mapping: key='{}', value='{}'", key, placeholder);
                }
            }
        }

        templateParams.putIfAbsent("otp", otp);
        templateParams.putIfAbsent("email", email);
        return templateParams;
    }

    private String resolveParamValue(String key, String email, String otp) {
        return switch (key) {
            case "otp" -> otp;
            case "email" -> email;
            default -> null;
        };
    }
}
