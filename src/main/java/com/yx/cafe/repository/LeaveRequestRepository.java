package com.yx.cafe.repository;

import com.yx.cafe.enums.LeaveStatus;
import com.yx.cafe.model.LeaveRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LeaveRequestRepository extends MongoRepository<LeaveRequest, String> {
    List<LeaveRequest> findByEmployeeId(String employeeId);
    List<LeaveRequest> findByStatus(LeaveStatus status);
    List<LeaveRequest> findByStatusIn(List<LeaveStatus> statuses);
    List<LeaveRequest> findByEmployeeIdAndStatus(String id, LeaveStatus leaveStatus);
}
