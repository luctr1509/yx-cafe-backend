package com.yx.cafe.dto.request;

import com.yx.cafe.enums.EmployeePosition;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmployeeApproveRequest {
    @NotNull(message = "Position is required")
    private EmployeePosition position;

    @NotNull(message = "Salary is required")
    private Double salary;
}
