package com.gov.training.repository;

import com.gov.training.model.Nomination;
import com.gov.training.model.NominationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NominationRepository extends JpaRepository<Nomination, Long> {
    Optional<Nomination> findByTrainingProgrammeIdAndOfficerId(Long trainingId, Long officerId);
    List<Nomination> findByTrainingProgrammeId(Long trainingId);
    long countByTrainingProgrammeId(Long trainingId);

    long countByTrainingProgrammeIdAndStatus(Long trainingId, NominationStatus status);

    /**
     * FIFO order for a given status within one training programme — earliest
     * nominatedAt first, id as a tiebreaker for nominations processed in the
     * same import batch (same timestamp down to the millisecond).
     */
    List<Nomination> findByTrainingProgrammeIdAndStatusOrderByNominatedAtAscIdAsc(Long trainingId, NominationStatus status);

    /** The next person in line on the waiting list — used when a seat frees up. */
    Optional<Nomination> findFirstByTrainingProgrammeIdAndStatusOrderByNominatedAtAscIdAsc(Long trainingId, NominationStatus status);
}
