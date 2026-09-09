package com.gov.training.controller;

import com.gov.training.dto.TrainingProgrammeDto;
import com.gov.training.model.TrainingProgramme;
import com.gov.training.service.TrainingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trainings")
@RequiredArgsConstructor
public class TrainingProgrammeController {

    private final TrainingService trainingService;

    @GetMapping
    public List<Map<String, Object>> getAll() {
        return trainingService.findAll().stream().map(this::withCapacity).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOne(@PathVariable Long id) {
        return withCapacity(trainingService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrainingProgramme create(@Valid @RequestBody TrainingProgrammeDto dto) {
        return trainingService.create(dto);
    }

    private Map<String, Object> withCapacity(TrainingProgramme t) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", t.getId());
        map.put("title", t.getTitle());
        map.put("trainingDate", t.getTrainingDate());
        map.put("venue", t.getVenue());
        map.put("trainerName", t.getTrainerName());
        map.put("maxParticipants", t.getMaxParticipants());
        map.put("confirmedCount", trainingService.confirmedCount(t.getId()));
        map.put("waitlistCount", trainingService.waitlistCount(t.getId()));
        return map;
    }
}
