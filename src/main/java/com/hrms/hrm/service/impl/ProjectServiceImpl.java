package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.Project;
import com.hrms.hrm.repository.ProjectRepository;
import com.hrms.hrm.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository repository;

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
        return repository.save(project);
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
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void deleteProject(UUID id) {
        repository.deleteById(id);
    }
}
