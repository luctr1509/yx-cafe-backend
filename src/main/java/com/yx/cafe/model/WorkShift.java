package com.yx.cafe.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Document(collection = "work_shifts")
public class WorkShift {
    @Id
    private String id;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String title;
    private List<String> employeeIds; // List of Employee IDs participating in this shift
}
