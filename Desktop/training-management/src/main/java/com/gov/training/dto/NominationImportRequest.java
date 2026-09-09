package com.gov.training.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * Represents one department's nomination submission for a training programme
 * (equivalent to the "nomination list" a department currently emails back).
 */
@Data
public class NominationImportRequest {
    @NotNull
    private Long departmentId;

    @NotEmpty
    private List<String> employeeNos;
}
