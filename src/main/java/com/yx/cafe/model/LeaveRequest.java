package com.yx.cafe.model;

import com.yx.cafe.enums.LeaveStatus;
import com.yx.cafe.enums.LeaveType;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Document(collection = "leave_requests")
public class LeaveRequest {
    @Id
    private String id;
    private LeaveType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;

    private LeaveStatus status;
    private LocalDateTime submissionDate;
    private LocalDateTime responseDate;
    private String adminComment;

    @DBRef
    private Employee employee;
}
