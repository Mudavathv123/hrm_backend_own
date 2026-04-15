package com.hrms.hrm.service;

import com.hrms.hrm.model.Project;

import java.util.List;
import java.util.UUID;

public interface ProjectService {
    List<Project> getAllProjects();
    Project getProjectById(UUID id);
    Project createProject(Project project);
    Project updateProject(UUID id, Project project);
    void deleteProject(UUID id);
    Project assignEmployees(UUID projectId, java.util.List<UUID> employeeIds);
    Project addProjectUpdate(UUID id, String updateText, String userName);
}
