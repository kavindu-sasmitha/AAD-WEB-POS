package com.gov.training.service;

import com.gov.training.dto.*;
import com.gov.training.exception.ResourceNotFoundException;
import com.gov.training.model.*;
import com.gov.training.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NominationService {

    private final NominationRepository nominationRepository;
    private final DuplicateAttemptRepository duplicateAttemptRepository;
    private final OfficerRepository officerRepository;
    private final DepartmentRepository departmentRepository;
    private final TrainingProgrammeRepository trainingProgrammeRepository;

    /**
     * Handles one department's nomination submission for a training programme.
     *
     * This replaces the manual step where a coordinator receives nomination
     * lists by email from every department and cross-checks them by eye.
     *
     * For each officer in the submitted list, in the order they arrive:
     *   - if nobody has nominated them for this training yet, it's a valid
     *     nomination and seat allocation (Task 2) decides what happens next:
     *       - a seat is still free (confirmed < maxParticipants) -> CONFIRM it
     *       - capacity is full                                   -> WAITLIST it,
     *         keeping its place strictly by arrival order (FIFO)
     *   - if another department already nominated them -> BLOCK it and log a
     *     DuplicateAttempt so the coordinator can see exactly who tried to
     *     double-nominate whom, and from which two departments. A blocked
     *     duplicate never takes a seat or a waiting-list place.
     *
     * Nothing is ever silently dropped: every outcome (confirmed, waitlisted,
     * or blocked) is visible in the response and, for duplicates, in the
     * audit trail (GET /api/trainings/{id}/duplicates).
     */
    @Transactional
    public NominationImportResult importNominations(Long trainingId, NominationImportRequest request) {
        TrainingProgramme training = trainingProgrammeRepository.findById(trainingId)
                .orElseThrow(() -> new ResourceNotFoundException("Training programme not found: " + trainingId));

        Department attemptingDept = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + request.getDepartmentId()));

        NominationImportResult result = new NominationImportResult();

        // Running count of confirmed seats, kept in memory so that seats fill
        // up correctly *within* this same batch too (e.g. a department submits
        // 5 names against 3 free seats: the first 3 in the list get CONFIRMED,
        // the other 2 get WAITLISTED, in the order they were ticked/submitted).
        long confirmedSoFar = nominationRepository
                .countByTrainingProgrammeIdAndStatus(trainingId, NominationStatus.CONFIRMED);

        for (String employeeNo : request.getEmployeeNos()) {
            Officer officer = officerRepository.findByEmployeeNo(employeeNo)
                    .orElseThrow(() -> new ResourceNotFoundException("Officer not found: " + employeeNo));

            Optional<Nomination> existing = nominationRepository
                    .findByTrainingProgrammeIdAndOfficerId(trainingId, officer.getId());

            if (existing.isPresent() && existing.get().getStatus() != NominationStatus.CANCELLED) {
                // ---- IDENTIFY: already nominated (confirmed or waitlisted) by someone else, log & flag ----
                Nomination clash = existing.get();
                Department originalDept = clash.getNominatingDepartment();

                DuplicateAttempt attempt = new DuplicateAttempt(
                        null, training, officer, originalDept, attemptingDept, LocalDateTime.now()
                );
                duplicateAttemptRepository.save(attempt);

                String message = String.format(
                        "%s (%s) was already nominated for this training by %s. Attempt by %s was blocked.",
                        officer.getFullName(), officer.getEmployeeNo(),
                        originalDept.getName(), attemptingDept.getName()
                );

                result.getDuplicatesBlocked().add(new DuplicateView(
                        officer.getEmployeeNo(),
                        officer.getFullName(),
                        originalDept.getName(),
                        attemptingDept.getName(),
                        attempt.getAttemptedAt(),
                        message
                ));
            } else {
                // ---- PREVENT layer relies on the DB unique constraint on
                // (training_programme_id, officer_id). That constraint applies
                // to ALL statuses, not just CONFIRMED, so if this officer has a
                // CANCELLED row for this training we must reactivate that same
                // row rather than insert a new one, or the constraint rejects it. ----
                // ---- Task 2: seat allocation, strictly by arrival order ----
                NominationStatus statusToAssign = confirmedSoFar < training.getMaxParticipants()
                        ? NominationStatus.CONFIRMED
                        : NominationStatus.WAITLISTED;

                Nomination nomination = existing.orElseGet(() ->
                        new Nomination(null, training, officer, attemptingDept, statusToAssign, LocalDateTime.now())
                );
                if (existing.isPresent()) {
                    nomination.setNominatingDepartment(attemptingDept);
                    nomination.setStatus(statusToAssign);
                    nomination.setNominatedAt(LocalDateTime.now());
                }
                nominationRepository.save(nomination);

                NominationView view = new NominationView(
                        nomination.getId(),
                        officer.getEmployeeNo(),
                        officer.getFullName(),
                        attemptingDept.getName(),
                        nomination.getStatus().name(),
                        null
                );

                if (statusToAssign == NominationStatus.CONFIRMED) {
                    confirmedSoFar++;
                    result.getConfirmed().add(view);
                } else {
                    result.getWaitlisted().add(view);
                }
            }
        }

        return result;
    }

    /** Confirmed nominations only — this is the "seats filled" list the UI shows. */
    public List<NominationView> getNominationsForTraining(Long trainingId) {
        return nominationRepository
                .findByTrainingProgrammeIdAndStatusOrderByNominatedAtAscIdAsc(trainingId, NominationStatus.CONFIRMED)
                .stream()
                .map(n -> new NominationView(
                        n.getId(),
                        n.getOfficer().getEmployeeNo(),
                        n.getOfficer().getFullName(),
                        n.getNominatingDepartment().getName(),
                        n.getStatus().name(),
                        null
                ))
                .collect(Collectors.toList());
    }

    /** The waiting list, in strict FIFO order, with each person's 1-based queue position. */
    public List<NominationView> getWaitlistForTraining(Long trainingId) {
        List<Nomination> waitlist = nominationRepository
                .findByTrainingProgrammeIdAndStatusOrderByNominatedAtAscIdAsc(trainingId, NominationStatus.WAITLISTED);

        List<NominationView> views = new java.util.ArrayList<>();
        int position = 1;
        for (Nomination n : waitlist) {
            views.add(new NominationView(
                    n.getId(),
                    n.getOfficer().getEmployeeNo(),
                    n.getOfficer().getFullName(),
                    n.getNominatingDepartment().getName(),
                    n.getStatus().name(),
                    position++
            ));
        }
        return views;
    }

    /**
     * Cancels a nomination. If the cancelled seat was CONFIRMED, the officer
     * who has been waiting longest (FIFO — earliest nominatedAt, then earliest
     * id) is automatically promoted to CONFIRMED, exactly as the organization's
     * rule requires: "the first eligible person on the waiting list should be
     * promoted".
     */
    @Transactional
    public CancellationResult cancelNomination(Long trainingId, Long nominationId) {
        Nomination nomination = nominationRepository.findById(nominationId)
                .orElseThrow(() -> new ResourceNotFoundException("Nomination not found: " + nominationId));

        if (!nomination.getTrainingProgramme().getId().equals(trainingId)) {
            throw new IllegalArgumentException("Nomination " + nominationId + " does not belong to training " + trainingId);
        }
        if (nomination.getStatus() == NominationStatus.CANCELLED) {
            throw new IllegalStateException("Nomination " + nominationId + " is already cancelled.");
        }

        boolean wasConfirmed = nomination.getStatus() == NominationStatus.CONFIRMED;
        nomination.setStatus(NominationStatus.CANCELLED);
        nominationRepository.save(nomination);

        CancellationResult result = new CancellationResult();
        result.setCancelledNominationId(nomination.getId());

        if (wasConfirmed) {
            Optional<Nomination> next = nominationRepository
                    .findFirstByTrainingProgrammeIdAndStatusOrderByNominatedAtAscIdAsc(trainingId, NominationStatus.WAITLISTED);

            if (next.isPresent()) {
                Nomination promotedNomination = next.get();
                promotedNomination.setStatus(NominationStatus.CONFIRMED);
                nominationRepository.save(promotedNomination);

                NominationView promotedView = new NominationView(
                        promotedNomination.getId(),
                        promotedNomination.getOfficer().getEmployeeNo(),
                        promotedNomination.getOfficer().getFullName(),
                        promotedNomination.getNominatingDepartment().getName(),
                        promotedNomination.getStatus().name(),
                        null
                );
                result.setPromoted(promotedView);
                result.setMessage(String.format(
                        "%s (%s) was promoted from the waiting list to fill the freed seat.",
                        promotedNomination.getOfficer().getFullName(), promotedNomination.getOfficer().getEmployeeNo()
                ));
            } else {
                result.setMessage("Seat freed. No one is on the waiting list.");
            }
        } else {
            result.setMessage("Nomination withdrawn from the waiting list.");
        }

        return result;
    }

    public List<DuplicateView> getDuplicateLogForTraining(Long trainingId) {
        return duplicateAttemptRepository.findByTrainingProgrammeIdOrderByAttemptedAtDesc(trainingId).stream()
                .map(a -> new DuplicateView(
                        a.getOfficer().getEmployeeNo(),
                        a.getOfficer().getFullName(),
                        a.getOriginalDepartment().getName(),
                        a.getAttemptingDepartment().getName(),
                        a.getAttemptedAt(),
                        String.format("%s was already nominated by %s when %s attempted to nominate them again.",
                                a.getOfficer().getFullName(), a.getOriginalDepartment().getName(),
                                a.getAttemptingDepartment().getName())
                ))
                .collect(Collectors.toList());
    }
}
