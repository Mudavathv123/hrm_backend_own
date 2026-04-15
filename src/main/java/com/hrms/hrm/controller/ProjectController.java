package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.model.Project;
import com.hrms.hrm.model.User;
import com.hrms.hrm.model.ProjectUpdate;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.service.ProjectService;
import com.hrms.hrm.service.AuditLogService;
import org.springframework.security.core.Authentication;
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
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Project>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllProjects(), "Projects fetched successfully"));
    }

    @PostMapping("/{id}/updates")
    public ResponseEntity<ApiResponse<Project>> addProjectUpdate(
            @PathVariable UUID id, 
            @RequestBody ProjectUpdate updateRequest,
            Authentication authentication) {
        
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Project project = service.getProjectById(id);
        
        boolean isPrivileged = user.getRole() == User.Role.ROLE_ADMIN || user.getRole() == User.Role.ROLE_HR;
        
        Employee empObj = user.getEmployee();
        String currentUserName = empObj != null ? (empObj.getFirstName() + " " + empObj.getLastName()) : user.getUsername();
        boolean isOwner = project.getOwner() != null && project.getOwner().equalsIgnoreCase(currentUserName);
        
        // Check if assigned
        boolean isAssigned = false;
        if (empObj != null) {
            UUID employeeId = empObj.getId();
            isAssigned = project.getAssignedEmployees().stream()
                    .anyMatch(e -> e.getId().equals(employeeId));
        }
        
        if (!isPrivileged && !isOwner && !isAssigned) {
            return ResponseEntity.status(403).body(ApiResponse.error("You are not authorized to post updates to this project. Only assigned employees can post."));
        }
        
        return ResponseEntity.ok(ApiResponse.success(service.addProjectUpdate(id, updateRequest.getText(), currentUserName), "Update added successfully"));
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
}
