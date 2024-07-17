package com.yx.cafe.dto.response;

import com.yx.cafe.enums.EmployeeGender;
import com.yx.cafe.enums.EmployeePosition;
import com.yx.cafe.enums.UserRole;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeResponse {
    private String email;
    private String firstName;
    private String lastName;
    private UserRole role;
    // Common user fields

    // Employee-specific fields (nullable)
    private EmployeePosition position;
    private String avatarUrl;
    private EmployeeGender gender;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private LocalDate hireDate;
    private Double salary;
}
