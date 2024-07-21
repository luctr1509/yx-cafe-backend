package com.yx.cafe.controller;

import com.yx.cafe.dto.request.EmployeeApproveRequest;
import com.yx.cafe.dto.request.EmployeeUpdateRequest;
import com.yx.cafe.dto.request.SalaryUpdateRequest;
import com.yx.cafe.dto.response.EmployeeResponse;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.model.Employee;
import com.yx.cafe.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<EmployeeResponse> getCurrentEmployee() {
        return ResponseEntity.ok(employeeService.getCurrentEmployee());
    }

    @PutMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<SuccessResponse> updateEmployeeDetails(
            @RequestBody @Valid EmployeeUpdateRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployeeDetails(request));
    }


    @PostMapping("/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> approveEmployee(@PathVariable String id,
                                                           @Valid @RequestBody EmployeeApproveRequest request) {
        return ResponseEntity.ok(employeeService.approveEmployee(id, request));
    }

    @DeleteMapping("/reject/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> rejectEmployee(@PathVariable String id) {
        return ResponseEntity.ok(employeeService.rejectEmployee(id));
    }

    @PutMapping("/salary/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> updateEmployeeSalary(@PathVariable String id,
                                                                @Valid @RequestBody SalaryUpdateRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployeeSalary(id, request));
    }

    @GetMapping("/unsigned")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Employee>> getUnsignedEmployees() {
        return ResponseEntity.ok(employeeService.getUnsignedEmployees());
    }

    @GetMapping("/signed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Employee>> getSignedEmployees() {
        return ResponseEntity.ok(employeeService.getSignedEmployees());
    }

    @GetMapping("/work-shift/{shiftId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Employee>> getEmployeesByWorkShift(
            @PathVariable String shiftId) {
        return ResponseEntity.ok(employeeService.getEmployeesByWorkShiftId(shiftId));
    }
}
