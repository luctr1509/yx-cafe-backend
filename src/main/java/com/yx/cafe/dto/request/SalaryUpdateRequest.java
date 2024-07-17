package com.yx.cafe.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SalaryUpdateRequest {
    @NotNull(message = "Salary is required")
    private Double salary;
}
