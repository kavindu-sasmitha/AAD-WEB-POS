package com.gov.training.controller;

import com.gov.training.dto.OfficerDto;
import com.gov.training.dto.OfficerView;
import com.gov.training.exception.ResourceNotFoundException;
import com.gov.training.model.Department;
import com.gov.training.model.Officer;
import com.gov.training.repository.DepartmentRepository;
import com.gov.training.repository.OfficerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/officers")
@RequiredArgsConstructor
public class OfficerController {

    private final OfficerRepository officerRepository;
    private final DepartmentRepository departmentRepository;

    @GetMapping
    public List<OfficerView> getAll() {
        return officerRepository.findAll().stream().map(this::toView).collect(Collectors.toList());
    }

    @GetMapping("/by-department/{departmentId}")
    public List<OfficerView> getByDepartment(@PathVariable Long departmentId) {
        return officerRepository.findByHomeDepartmentId(departmentId).stream().map(this::toView).collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfficerView create(@Valid @RequestBody OfficerDto dto) {
        Department dept = departmentRepository.findById(dto.getHomeDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + dto.getHomeDepartmentId()));
        Officer officer = new Officer(null, dto.getEmployeeNo(), dto.getFullName(), dept);
        return toView(officerRepository.save(officer));
    }

    private OfficerView toView(Officer o) {
        return new OfficerView(
                o.getId(),
                o.getEmployeeNo(),
                o.getFullName(),
                o.getHomeDepartment().getId(),
                o.getHomeDepartment().getName()
        );
    }
}