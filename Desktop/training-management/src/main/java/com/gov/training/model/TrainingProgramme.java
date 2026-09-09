package com.gov.training.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "training_programmes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainingProgramme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private LocalDate trainingDate;

    @Column(nullable = false)
    private String venue;

    @Column(nullable = false)
    private String trainerName;

    @Column(nullable = false)
    private Integer maxParticipants;
}
