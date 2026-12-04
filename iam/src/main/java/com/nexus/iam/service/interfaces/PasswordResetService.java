package com.nexus.iam.service.interfaces;

import com.nexus.iam.dto.OtpRequestResult;

public interface PasswordResetService {
    OtpRequestResult requestOtp(String email, Long userId);

    void resetPassword(String email, String otp, String newPassword);
}
