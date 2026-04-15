package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.model.Project;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hrms/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService service;
    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Project>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllProjects(), "Projects fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.getProjectById(id), "Project fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Project>> create(@RequestBody Project project) {
        Project saved = service.createProject(project);
        auditLogService.log("CREATE", "PROJECTS", "Created project: " + saved.getName());
        return ResponseEntity.ok(ApiResponse.success(saved, "Project created successfully"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> update(@PathVariable UUID id, @RequestBody Project project) {
        Project updated = service.updateProject(id, project);
        auditLogService.log("UPDATE", "PROJECTS", "Updated project: " + updated.getName());
        return ResponseEntity.ok(ApiResponse.success(updated, "Project updated successfully"));
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<Project>> assignEmployees(@PathVariable UUID id, @RequestBody List<UUID> employeeIds) {
        Project updated = service.assignEmployees(id, employeeIds);
        auditLogService.log("UPDATE", "PROJECTS", "Assigned members to project: " + updated.getName());
        return ResponseEntity.ok(ApiResponse.success(updated, "Employees assigned successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.deleteProject(id);
        auditLogService.log("DELETE", "PROJECTS", "Deleted project with ID: " + id);
        return ResponseEntity.ok(ApiResponse.success(null, "Project deleted successfully"));
    }

    @PostMapping("/{id}/updates")
    public ResponseEntity<ApiResponse<Project>> addUpdate(@PathVariable UUID id, @RequestBody java.util.Map<String, String> payload) {
        String text = payload.get("text");
        Project updated = service.addProjectUpdate(id, text);
        return ResponseEntity.ok(ApiResponse.success(updated, "Live tracking update added successfully"));
    }
}
