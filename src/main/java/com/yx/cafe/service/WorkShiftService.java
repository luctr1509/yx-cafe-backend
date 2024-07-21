package com.yx.cafe.service;

import com.yx.cafe.dto.request.WorkShiftCreateRequest;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.exception.BusinessException;
import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.exception.NotFoundException;
import com.yx.cafe.exception.ValidationException;
import com.yx.cafe.model.User;
import com.yx.cafe.model.WorkShift;
import com.yx.cafe.model.security.UserPrincipal;
import com.yx.cafe.repository.UserRepository;
import com.yx.cafe.repository.WorkShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkShiftService {
    private final WorkShiftRepository workShiftRepository;
    private final UserRepository userRepository;

    public List<WorkShift> getAllWorkShifts() {
        try {
            return workShiftRepository.findAll();
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve work shifts: " + e.getMessage());
        }
    }

    public SuccessResponse createWorkShift(WorkShiftCreateRequest request) {
        try {
            // Validate request
            if (request.getDate().isBefore(LocalDate.now())) {
                throw new ValidationException("Shift date cannot be in the past");
            }
            if (request.getStartTime().isAfter(request.getEndTime())) {
                throw new ValidationException("End time must be after start time");
            }

            // Verify all employee IDs exist
            List<String> employeeIds = request.getEmployeeIds();
            List<String> existingEmployeeIds = userRepository.findAllById(employeeIds)
                    .stream()
                    .map(User::getId)
                    .toList();

            if (existingEmployeeIds.size() != employeeIds.size()) {
                List<String> missingIds = new ArrayList<>(employeeIds);
                missingIds.removeAll(existingEmployeeIds);
                throw new NotFoundException("Employees not found with IDs: " + missingIds);
            }

            // Create a new work shift
            WorkShift workShift = new WorkShift();
            workShift.setTitle(request.getTitle());
            workShift.setDate(request.getDate());
            workShift.setStartTime(request.getStartTime());
            workShift.setEndTime(request.getEndTime());
            workShift.setEmployeeIds(employeeIds); // Set the IDs directly

            workShiftRepository.save(workShift);
            return new SuccessResponse("Work shift created successfully");

        } catch (ValidationException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to create work shift: " + e.getMessage());
        }
    }

    public SuccessResponse deleteWorkShift(String id) {
        try {
            WorkShift workShift = workShiftRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Work shift not found with id: " + id));

            // Business rule validation
            if (LocalDate.now().until(workShift.getDate(), ChronoUnit.DAYS) < 7) {
                throw new BusinessException("Cannot delete work shift less than 7 days before the shift date");
            }

            workShiftRepository.deleteById(id);
            return new SuccessResponse("Work shift deleted successfully");

        } catch (NotFoundException | BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to delete work shift: " + e.getMessage());
        }
    }

    public List<WorkShift> getWorkShiftsByEmployee() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String loggedInUserId = userPrincipal.getId();

            return workShiftRepository.findByEmployeeIdsContaining(loggedInUserId);
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve employee work shifts: " + e.getMessage());
        }
    }
}
