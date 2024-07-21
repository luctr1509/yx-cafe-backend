package com.yx.cafe.repository;

import com.yx.cafe.model.WorkShift;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface WorkShiftRepository extends MongoRepository<WorkShift, String> {
    List<WorkShift> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<WorkShift> findByEmployeeIdsContaining(String employeeId);
}
