package com.yx.cafe.dto.request;

import com.yx.cafe.enums.LeaveStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaveReplyRequest {
    @NotNull(message = "Status is required")
    private LeaveStatus status;

    @Size(max = 500, message = "Comment cannot exceed 500 characters")
    private String adminComment;
}
