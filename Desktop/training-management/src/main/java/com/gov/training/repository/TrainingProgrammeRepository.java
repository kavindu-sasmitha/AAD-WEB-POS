package com.gov.training.repository;

import com.gov.training.model.TrainingProgramme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingProgrammeRepository extends JpaRepository<TrainingProgramme, Long> {
}
