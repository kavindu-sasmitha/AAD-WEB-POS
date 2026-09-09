package com.gov.training.controller;

import com.gov.training.dto.CancellationResult;
import com.gov.training.dto.DuplicateView;
import com.gov.training.dto.NominationImportRequest;
import com.gov.training.dto.NominationImportResult;
import com.gov.training.dto.NominationView;
import com.gov.training.service.NominationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainings/{trainingId}/nominations")
@RequiredArgsConstructor
public class NominationController {

    private final NominationService nominationService;


    @PostMapping("/import")
    public NominationImportResult importNominations(
            @PathVariable Long trainingId,
            @Valid @RequestBody NominationImportRequest request) {
        return nominationService.importNominations(trainingId, request);
    }

    @GetMapping
    public List<NominationView> getNominations(@PathVariable Long trainingId) {
        return nominationService.getNominationsForTraining(trainingId);
    }

    @GetMapping("/duplicates")
    public List<DuplicateView> getDuplicates(@PathVariable Long trainingId) {
        return nominationService.getDuplicateLogForTraining(trainingId);
    }

    @GetMapping("/waitlist")
    public List<NominationView> getWaitlist(@PathVariable Long trainingId) {
        return nominationService.getWaitlistForTraining(trainingId);
    }

    /**
     * Cancels a nomination (confirmed or waitlisted). If it was CONFIRMED,
     * the longest-waiting person on the waiting list is auto-promoted to
     * fill the freed seat — see NominationService.cancelNomination.
     */
    @DeleteMapping("/{nominationId}")
    public CancellationResult cancelNomination(
            @PathVariable Long trainingId,
            @PathVariable Long nominationId) {
        return nominationService.cancelNomination(trainingId, nominationId);
    }
}
