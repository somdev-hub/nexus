package com.nexus.iam.service;

public interface PasswordResetService {
    void requestOtp(String email);
    void resetPassword(String email, String otp, String newPassword);
}
