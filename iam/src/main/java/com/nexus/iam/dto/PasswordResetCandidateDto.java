package com.nexus.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * A local account that matched the email provided on the forgot-password form. Returned to the
 * client only when several accounts share the same personal email, so the user can pick which
 * account they want to reset.
 */
@Data
@AllArgsConstructor
public class PasswordResetCandidateDto {
    private Long id;
    private String fullName;
    private String email;
}
