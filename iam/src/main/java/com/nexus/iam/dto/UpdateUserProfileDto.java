package com.nexus.iam.dto;

import com.nexus.iam.entities.Gender;
import lombok.Data;

import java.sql.Date;

@Data
public class UpdateUserProfileDto {
    private String name;
    private String phone;
    private String address;
    private String personalEmail;
    private Gender gender;
    private Date dateOfBirth;
}
