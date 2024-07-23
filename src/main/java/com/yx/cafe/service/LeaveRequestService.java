package com.yx.cafe.service;

import com.yx.cafe.dto.request.LeaveReplyRequest;
import com.yx.cafe.dto.request.LeaveSubmitRequest;
import com.yx.cafe.dto.response.LeaveAmountStatusResponse;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.enums.LeaveStatus;
import com.yx.cafe.enums.LeaveType;
import com.yx.cafe.exception.BusinessException;
import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.exception.NotFoundException;
import com.yx.cafe.exception.ValidationException;
import com.yx.cafe.model.Employee;
import com.yx.cafe.model.LeaveRequest;
import com.yx.cafe.model.security.UserPrincipal;
import com.yx.cafe.repository.LeaveRequestRepository;
import com.yx.cafe.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaveRequestService {
    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository, UserRepository userRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.userRepository = userRepository;
    }

    public SuccessResponse submitLeaveRequest(LeaveSubmitRequest request) {
        try {
            LocalDate startDate = request.getStartDate();
            LocalDate endDate = request.getEndDate();

            // Validate if start date is before end date
            if (startDate.isAfter(endDate)) {
                throw new ValidationException("End date must be after start date");
            }

            // Validate if start date is not in the past (or change to isAfter(LocalDate.now()) if you want to allow future only)
            if (startDate.isBefore(LocalDate.now())) {
                throw new ValidationException("Start date cannot be in the past");
            }

            // Get logged-in user's ID from the security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String loggedInUserId = userPrincipal.getId();

            // Fetch the employee using the user ID
            Employee employee = (Employee) userRepository.findById(loggedInUserId)
                    .orElseThrow(() -> new NotFoundException("Employee not found with id: " + loggedInUserId));

            // Check for overlapping leave requests for this employee
            List<LeaveRequest> existingLeaves = leaveRequestRepository.findByEmployeeId(loggedInUserId);
            for (LeaveRequest existing : existingLeaves) {
                // If existing period overlaps with new request period
                if (!(endDate.isBefore(existing.getStartDate()) || startDate.isAfter(existing.getEndDate()))) {
                    throw new ValidationException("Leave request period overlaps with an existing leave");
                }
            }

            // Check if leave type is PAID and the employee has sufficient remaining leaves
            if (request.getType() == LeaveType.PAID) {
                int totalDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

                if (employee.getRemainingLeaves() < totalDays) {
                    throw new BusinessException("Not enough remaining paid leaves");
                }

                // Deduct the used leaves from the employee's remaining leaves
                employee.setRemainingLeaves(employee.getRemainingLeaves() - totalDays);
                userRepository.save(employee); // Save the updated employee's remaining leaves
            }

            // Create a new leave request and populate its fields
            LeaveRequest leaveRequest = new LeaveRequest();
            leaveRequest.setEmployee(employee);
            leaveRequest.setSubmissionDate(LocalDateTime.now());
            leaveRequest.setStartDate(startDate);
            leaveRequest.setEndDate(endDate);
            leaveRequest.setReason(request.getReason());
            leaveRequest.setType(request.getType());
            leaveRequest.setStatus(LeaveStatus.PENDING);

            // Save the leave request to the repository
            leaveRequestRepository.save(leaveRequest);

            // Return a success response
            return new SuccessResponse("Leave request submitted successfully");

        } catch (ValidationException | NotFoundException | BusinessException e) {
            // Rethrow known exceptions
            throw e;
        } catch (Exception e) {
            // Catch and handle other unexpected exceptions
            throw new DatabaseException("Failed to submit leave request: " + e.getMessage());
        }
    }


    public SuccessResponse updateLeaveRequest(String requestId, LeaveReplyRequest request) {
        try {
            if (request.getStatus() == null) {
                throw new ValidationException("Status is required");
            }

            LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                    .orElseThrow(() -> new NotFoundException("Leave request not found with id: " + requestId));

            if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
                throw new BusinessException("Cannot update already processed leave request");
            }

            leaveRequest.setStatus(request.getStatus());
            leaveRequest.setResponseDate(LocalDateTime.now());
            leaveRequest.setAdminComment(request.getAdminComment());

            leaveRequestRepository.save(leaveRequest);
            return new SuccessResponse("Leave request updated successfully");

        } catch (ValidationException | NotFoundException | BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to update leave request: " + e.getMessage());
        }
    }

    public List<LeaveRequest> getPendingLeaveRequests() {
        try {
            return leaveRequestRepository.findByStatus(LeaveStatus.PENDING);
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve pending leave requests: " + e.getMessage());
        }
    }

    public List<LeaveRequest> getReviewedLeaveRequests() {
        try {
            return leaveRequestRepository.findByStatusIn(List.of(LeaveStatus.APPROVED, LeaveStatus.REJECTED));
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve reviewed leave requests: " + e.getMessage());
        }
    }

    public List<LeaveRequest> getEmployeeLeaveRequests() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String loggedInUserId = userPrincipal.getId();

            return leaveRequestRepository.findByEmployeeId(loggedInUserId);
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve employee leave requests: " + e.getMessage());
        }
    }

    public LeaveAmountStatusResponse getTakenLeaves() {
        try {
            // Get logged-in user's ID from the security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String loggedInUserId = userPrincipal.getId();

            // Fetch all approved leave requests for the employee
            List<LeaveRequest> leaveRequests = leaveRequestRepository.findByEmployeeIdAndStatus(loggedInUserId, LeaveStatus.APPROVED);

            // Calculate counts for paid and unpaid leaves
            int paidLeavesTaken = 0;
            int unpaidLeavesTaken = 0;

            for (LeaveRequest request : leaveRequests) {
                int daysTaken = request.getEndDate().getDayOfYear() - request.getStartDate().getDayOfYear() + 1;

                if (request.getType() == LeaveType.PAID) {
                    paidLeavesTaken += daysTaken;
                } else if (request.getType() == LeaveType.UNPAID) {
                    unpaidLeavesTaken += daysTaken;
                }
            }

            // Return the result as a response DTO
            return new LeaveAmountStatusResponse(unpaidLeavesTaken, paidLeavesTaken);

        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve taken leaves: " + e.getMessage());
        }
    }
}
