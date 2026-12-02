package com.nexus.iam.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Result of a forgot-password OTP request. When several accounts share the
 * provided personal email, {@code requiresSelection} is true and
 * {@code candidates} lists the accounts for the user to choose from; the OTP is
 * only sent once a candidate is selected.
 */
@Data
@AllArgsConstructor
public class OtpRequestResult {
    private boolean requiresSelection;
    private List<PasswordResetCandidateDto> candidates;

    public static OtpRequestResult otpSent() {
        return new OtpRequestResult(false, List.of());
    }

    public static OtpRequestResult selectionRequired(List<PasswordResetCandidateDto> candidates) {
        return new OtpRequestResult(true, candidates);
    }
}
