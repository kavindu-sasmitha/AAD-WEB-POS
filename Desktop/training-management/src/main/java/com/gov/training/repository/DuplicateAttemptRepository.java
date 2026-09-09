package com.gov.training.repository;

import com.gov.training.model.DuplicateAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DuplicateAttemptRepository extends JpaRepository<DuplicateAttempt, Long> {
    List<DuplicateAttempt> findByTrainingProgrammeIdOrderByAttemptedAtDesc(Long trainingId);
}
