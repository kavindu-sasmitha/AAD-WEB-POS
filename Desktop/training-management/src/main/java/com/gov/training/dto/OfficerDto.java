package com.gov.training.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OfficerDto {
    @NotBlank
    private String employeeNo;
    @NotBlank
    private String fullName;
    @NotNull
    private Long homeDepartmentId;
}
