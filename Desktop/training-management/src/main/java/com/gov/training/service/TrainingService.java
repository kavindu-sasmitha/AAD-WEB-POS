package com.gov.training.service;

import com.gov.training.dto.TrainingProgrammeDto;
import com.gov.training.exception.ResourceNotFoundException;
import com.gov.training.model.NominationStatus;
import com.gov.training.model.TrainingProgramme;
import com.gov.training.repository.NominationRepository;
import com.gov.training.repository.TrainingProgrammeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingProgrammeRepository trainingProgrammeRepository;
    private final NominationRepository nominationRepository;

    public TrainingProgramme create(TrainingProgrammeDto dto) {
        TrainingProgramme t = new TrainingProgramme(
                null, dto.getTitle(), dto.getTrainingDate(), dto.getVenue(),
                dto.getTrainerName(), dto.getMaxParticipants()
        );
        return trainingProgrammeRepository.save(t);
    }

    public List<TrainingProgramme> findAll() {
        return trainingProgrammeRepository.findAll();
    }

    public TrainingProgramme findById(Long id) {
        return trainingProgrammeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Training programme not found: " + id));
    }

    /** How many confirmed seats are filled vs the programme's max capacity. */
    public long confirmedCount(Long trainingId) {
        return nominationRepository.countByTrainingProgrammeIdAndStatus(trainingId, NominationStatus.CONFIRMED);
    }

    /** How many people are currently on the waiting list for this programme. */
    public long waitlistCount(Long trainingId) {
        return nominationRepository.countByTrainingProgrammeIdAndStatus(trainingId, NominationStatus.WAITLISTED);
    }
}
