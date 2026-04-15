package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.Project;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.repository.ProjectRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.service.ProjectService;
import com.hrms.hrm.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository repository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    public List<Project> getAllProjects() {
        return repository.findAll();
    }

    @Override
    public Project getProjectById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Project not found"));
    }

    @Override
    @Transactional
    public Project createProject(Project project) {
        Project saved = repository.save(project);
        auditLogService.log("CREATE", "PROJECTS", "Created project: " + saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public Project updateProject(UUID id, Project projectDetails) {
        Project existing = getProjectById(id);
        existing.setName(projectDetails.getName());
        existing.setOwner(projectDetails.getOwner());
        existing.setDepartment(projectDetails.getDepartment());
        existing.setPhase(projectDetails.getPhase());
        existing.setProgress(projectDetails.getProgress());
        existing.setHealth(projectDetails.getHealth());
        existing.setBudgetUsed(projectDetails.getBudgetUsed());
        existing.setTeamSize(projectDetails.getTeamSize());
        existing.setDeadline(projectDetails.getDeadline());
        existing.setPriority(projectDetails.getPriority());
        existing.setRiskNotes(projectDetails.getRiskNotes());
        existing.setNextMilestone(projectDetails.getNextMilestone());
        
        if (projectDetails.getAssignedEmployees() != null) {
            existing.setAssignedEmployees(projectDetails.getAssignedEmployees());
        }
        
        Project saved = repository.save(existing);
        auditLogService.log("UPDATE", "PROJECTS", "Updated project: " + saved.getName() + " (Phase: " + saved.getPhase() + ")");
        return saved;
    }

    @Override
    @Transactional
    public void deleteProject(UUID id) {
        Project project = getProjectById(id);
        repository.deleteById(id);
        auditLogService.log("DELETE", "PROJECTS", "Deleted project: " + project.getName());
    }

    @Override
    @Transactional
    public Project assignEmployees(UUID projectId, java.util.List<UUID> employeeIds) {
        Project project = getProjectById(projectId);
        java.util.List<Employee> employees = employeeRepository.findAllById(employeeIds);
        project.setAssignedEmployees(employees);
        Project saved = repository.save(project);
        auditLogService.log("UPDATE", "PROJECTS", "Assigned " + employees.size() + " employee(s) to project: " + saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public Project addProjectUpdate(UUID id, String updateText, String userName) {
        Project project = getProjectById(id);
        if (project.getRecentUpdates() == null) {
            project.setRecentUpdates(new ArrayList<>());
        }
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
        project.getRecentUpdates().add(0, "[" + timestamp + "] " + userName + ": " + updateText);
        Project saved = repository.save(project);
        auditLogService.log("UPDATE", "PROJECTS", "Added live tracking update to project: " + saved.getName());
        return saved;
    }
}
