package com.gov.training.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * An officer is identified by a unique employeeNo (NOT by name).
 * This matters for duplicate detection: two officers can share the same
 * display name (e.g. "A. Perera"), so name alone is not a safe identity key.
 */
@Entity
@Table(name = "officers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Officer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String employeeNo;

    @Column(nullable = false)
    private String fullName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "home_department_id", nullable = false)
    private Department homeDepartment;
}
