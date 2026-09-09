package com.gov.training.repository;

import com.gov.training.model.Officer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OfficerRepository extends JpaRepository<Officer, Long> {
    Optional<Officer> findByEmployeeNo(String employeeNo);
    List<Officer> findByHomeDepartmentId(Long departmentId);
}
