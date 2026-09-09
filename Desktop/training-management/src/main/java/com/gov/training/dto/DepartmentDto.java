package com.gov.training.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DepartmentDto {
    @NotBlank
    private String name;
    @NotBlank
    private String code;
}
