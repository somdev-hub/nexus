package com.nexus.iam.dto;

import lombok.Data;

@Data
public class ForgotPasswordRequest {
    private String email;
    /**
     * Selected account id, sent back after the user picks one of several candidates.
     */
    private Long userId;
}
