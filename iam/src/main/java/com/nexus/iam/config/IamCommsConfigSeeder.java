package com.nexus.iam.config;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.nexus.iam.entities.IamCommsConfig;
import com.nexus.iam.entities.enums.CommType;
import com.nexus.iam.entities.enums.CommsTriggerPoint;
import com.nexus.iam.repository.IamCommsConfigRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * Seeds the IAM comms configuration for the password reset email event.
 * <p>
 * The {@code commParams} keys mirror the placeholders used by the password reset
 * HTML template ({@code ${email}} and {@code ${otp}}). The template name must
 * match the {@code cms.t_event_template} row used by CMS (by convention the
 * template name is the same as the trigger point, e.g.
 * {@code PASSWORD_RESET_MAIL_EVENT}).
 * <p>
 * A row that was auto-seeded in an earlier build with the legacy template name
 * {@code password-reset-otp} is reconciled to the configured template name,
 * because that legacy name has no matching CMS template. Any other existing
 * configuration is left untouched so the row can still be adjusted directly in
 * {@code iam.t_iam_comms_config}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IamCommsConfigSeeder implements ApplicationRunner {

    /**
     * Template name used by the first IAM build of this feature. It never had a
     * matching CMS template, so auto-seeded rows still using it are safe to
     * correct on startup.
     */
    private static final Set<String> LEGACY_TEMPLATE_NAMES = Set.of("password-reset-otp");

    private static final List<Map<String, String>> PASSWORD_RESET_COMM_PARAMS = List.of(
            Map.of("key", "email", "value", "email"),
            Map.of("key", "otp", "value", "otp"));

    private final IamCommsConfigRepository iamCommsConfigRepository;

    @Value("${password.reset.email.template.name:PASSWORD_RESET_MAIL_EVENT}")
    private String passwordResetTemplateName;

    @Override
    public void run(ApplicationArguments args) {
        String triggerPoint = CommsTriggerPoint.PASSWORD_RESET_MAIL_EVENT.name();
        try {
            IamCommsConfig existing = iamCommsConfigRepository.findByCommsTriggerPoint(triggerPoint).orElse(null);
            if (existing != null) {
                reconcileLegacyConfig(existing, triggerPoint);
                return;
            }

            IamCommsConfig config = new IamCommsConfig();
            config.setCommsTriggerPoint(triggerPoint);
            config.setTemplateName(passwordResetTemplateName);
            config.setCommType(CommType.EMAIL);
            config.setCommParams(PASSWORD_RESET_COMM_PARAMS);
            config.setIsActive(true);
            iamCommsConfigRepository.save(config);

            log.info("Configured IAM comms event '{}' with template '{}' and params {email, otp}.",
                    triggerPoint, passwordResetTemplateName);
        } catch (DataIntegrityViolationException e) {
            log.warn("Could not seed IAM comms config for '{}' because template name '{}' is already used by "
                            + "another config. Update the existing row in iam.t_iam_comms_config to use trigger "
                            + "point '{}'.",
                    triggerPoint, passwordResetTemplateName, triggerPoint);
        } catch (Exception e) {
            log.warn("Could not seed IAM comms config for '{}': {}", triggerPoint, e.getMessage());
        }
    }

    /**
     * Corrects auto-seeded rows that still point at the legacy template name.
     * Any other configuration (including a deliberately customised template
     * name) is preserved.
     */
    private void reconcileLegacyConfig(IamCommsConfig config, String triggerPoint) {
        String currentTemplateName = config.getTemplateName();
        boolean isLegacy = !StringUtils.hasText(currentTemplateName)
                || LEGACY_TEMPLATE_NAMES.contains(currentTemplateName);

        if (!isLegacy) {
            log.info("IAM comms config for '{}' already exists with template '{}'; leaving it unchanged.",
                    triggerPoint, currentTemplateName);
            return;
        }

        config.setTemplateName(passwordResetTemplateName);
        if (config.getCommType() == null) {
            config.setCommType(CommType.EMAIL);
        }
        if (CollectionUtils.isEmpty(config.getCommParams())) {
            config.setCommParams(PASSWORD_RESET_COMM_PARAMS);
        }
        if (config.getIsActive() == null) {
            config.setIsActive(true);
        }
        iamCommsConfigRepository.save(config);

        log.info("Updated IAM comms event '{}' from legacy template '{}' to '{}' so it matches CMS.",
                triggerPoint, currentTemplateName, passwordResetTemplateName);
    }
}
