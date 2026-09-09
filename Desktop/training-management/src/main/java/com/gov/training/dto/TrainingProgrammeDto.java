package com.gov.training.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TrainingProgrammeDto {
    @NotBlank
    private String title;
    @NotNull
    private LocalDate trainingDate;
    @NotBlank
    private String venue;
    @NotBlank
    private String trainerName;
    @NotNull
    @Min(1)
    private Integer maxParticipants;
}
