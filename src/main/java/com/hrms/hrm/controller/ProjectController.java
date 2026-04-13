package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.model.Project;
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
        return ResponseEntity.ok(ApiResponse.success(service.createProject(project), "Project created successfully"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> update(@PathVariable UUID id, @RequestBody Project project) {
        return ResponseEntity.ok(ApiResponse.success(service.updateProject(id, project), "Project updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Project deleted successfully"));
    }
}
