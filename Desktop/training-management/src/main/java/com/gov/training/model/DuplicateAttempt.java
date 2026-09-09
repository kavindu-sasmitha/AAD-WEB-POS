package com.gov.training.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * IDENTIFY layer: every time a department tries to nominate an officer who is
 * already confirmed for the same training (by any department), we don't just
 * silently drop it - we log it here so the coordinator has a visible,
 * searchable audit trail instead of manually cross-checking Excel files/emails.
 */
@Entity
@Table(name = "duplicate_attempts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "training_programme_id", nullable = false)
    private TrainingProgramme trainingProgramme;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "officer_id", nullable = false)
    private Officer officer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_department_id", nullable = false)
    private Department originalDepartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempting_department_id", nullable = false)
    private Department attemptingDepartment;

    @Column(nullable = false)
    private LocalDateTime attemptedAt;
}
