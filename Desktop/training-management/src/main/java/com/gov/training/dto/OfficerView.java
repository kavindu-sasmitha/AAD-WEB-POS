package com.gov.training.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfficerView {
    private Long id;
    private String employeeNo;
    private String fullName;
    private Long homeDepartmentId;
    private String homeDepartmentName;
}