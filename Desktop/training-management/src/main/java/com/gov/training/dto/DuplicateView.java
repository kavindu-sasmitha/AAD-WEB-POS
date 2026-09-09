package com.gov.training.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateView {
    private String employeeNo;
    private String officerName;
    private String originalDepartment;
    private String attemptingDepartment;
    private LocalDateTime attemptedAt;
    private String message;
}
