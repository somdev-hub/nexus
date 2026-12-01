package com.nexus.iam.dto;

import lombok.Data;

@Data
public class ResetPasswordRequest {
    private String email;
    private String otp;
    private String password;
    private String confirmPassword;
}
