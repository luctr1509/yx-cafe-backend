package com.yx.cafe.controller;

import com.yx.cafe.dto.request.LeaveReplyRequest;
import com.yx.cafe.dto.request.LeaveSubmitRequest;
import com.yx.cafe.dto.response.LeaveAmountStatusResponse;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.model.LeaveRequest;
import com.yx.cafe.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<SuccessResponse> submitLeaveRequest(
            @Valid @RequestBody LeaveSubmitRequest leaveApplyRequest) {
        return ResponseEntity.ok(leaveRequestService.submitLeaveRequest(leaveApplyRequest));
    }

    @GetMapping("/employee")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<LeaveRequest>> getEmployeeLeaveRequests() {
        return ResponseEntity.ok(leaveRequestService.getEmployeeLeaveRequests());
    }

    @GetMapping("/employee/taken")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<LeaveAmountStatusResponse> getTakenLeaves() {
        return ResponseEntity.ok(leaveRequestService.getTakenLeaves());
    }

    @GetMapping("/reviewed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LeaveRequest>> getReviewedLeaveRequests() {
        return ResponseEntity.ok(leaveRequestService.getReviewedLeaveRequests());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LeaveRequest>> getPendingLeaveRequests() {
        return ResponseEntity.ok(leaveRequestService.getPendingLeaveRequests());
    }

    @PutMapping("/{requestId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> updateLeaveRequest(@PathVariable String requestId,
                                                              @Valid @RequestBody LeaveReplyRequest leaveReplyRequest) {
        return ResponseEntity.ok(leaveRequestService.updateLeaveRequest(requestId, leaveReplyRequest));
    }
}
