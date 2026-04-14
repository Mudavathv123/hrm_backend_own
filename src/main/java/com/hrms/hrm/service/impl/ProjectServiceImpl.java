package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.Project;
import com.hrms.hrm.repository.ProjectRepository;
import com.hrms.hrm.service.ProjectService;
import com.hrms.hrm.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository repository;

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
}
