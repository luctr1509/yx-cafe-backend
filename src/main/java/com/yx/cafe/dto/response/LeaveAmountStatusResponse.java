package com.yx.cafe.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaveAmountStatusResponse {
    private Integer unpaidLeavesTaken;
    private Integer paidLeavesTaken;
}
