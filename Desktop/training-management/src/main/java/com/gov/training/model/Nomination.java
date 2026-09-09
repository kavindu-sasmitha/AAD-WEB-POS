package com.gov.training.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * PREVENT layer: the unique constraint below makes it physically impossible
 * for the same officer to hold two CONFIRMED nomination rows for the same
 * training programme, no matter which department submitted it or in what order.
 */
@Entity
@Table(
    name = "nominations",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_officer_per_training",
        columnNames = {"training_programme_id", "officer_id"}
    )
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Nomination {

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
    @JoinColumn(name = "nominating_department_id", nullable = false)
    private Department nominatingDepartment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NominationStatus status;

    @Column(nullable = false)
    private LocalDateTime nominatedAt;
}
