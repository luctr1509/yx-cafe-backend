package com.yx.cafe.controller;

import com.yx.cafe.dto.request.WorkShiftCreateRequest;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.model.WorkShift;
import com.yx.cafe.service.WorkShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-shifts")
@RequiredArgsConstructor
public class WorkShiftController {
    private final WorkShiftService workShiftService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<WorkShift>> getAllWorkShifts() {
        return ResponseEntity.ok(workShiftService.getAllWorkShifts());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> createWorkShift(
            @Valid @RequestBody WorkShiftCreateRequest request) {
        return ResponseEntity.ok(workShiftService.createWorkShift(request));
    }

    @GetMapping("/employee")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<List<WorkShift>> getWorkShiftsByEmployee() {
        return ResponseEntity.ok(workShiftService.getWorkShiftsByEmployee());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> deleteWorkShift(@PathVariable String id) {
        return ResponseEntity.ok(workShiftService.deleteWorkShift(id));
    }
}
