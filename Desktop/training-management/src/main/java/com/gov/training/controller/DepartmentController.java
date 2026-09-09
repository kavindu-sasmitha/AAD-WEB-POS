package com.gov.training.controller;

import com.gov.training.dto.DepartmentDto;
import com.gov.training.model.Department;
import com.gov.training.repository.DepartmentRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentRepository departmentRepository;

    @GetMapping
    public List<Department> getAll() {
        return departmentRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Department create(@Valid @RequestBody DepartmentDto dto) {
        Department department = new Department(null, dto.getName(), dto.getCode());
        return departmentRepository.save(department);
    }
}
