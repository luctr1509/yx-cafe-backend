package com.yx.cafe.model;

import com.yx.cafe.enums.EmployeeGender;
import com.yx.cafe.enums.EmployeePosition;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Document(collection = "users")
public class Employee extends User {
    private EmployeePosition position;
    private String avatarUrl;
    private EmployeeGender gender;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private LocalDate hireDate;
    private Double salary;
    private Integer remainingLeaves;
}
