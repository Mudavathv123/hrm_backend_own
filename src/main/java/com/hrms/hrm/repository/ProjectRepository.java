package com.hrms.hrm.repository;

import com.hrms.hrm.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByAssignedEmployeesId(UUID employeeId);
}
