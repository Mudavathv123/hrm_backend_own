package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.EmployeePerformanceMetrics;
import com.hrms.hrm.model.PerformanceReview;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hrms/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService service;
    private final AuditLogService auditLogService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PerformanceReview>>> getAll(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        boolean isPrivileged = user.getRole() == User.Role.ROLE_ADMIN || 
                             user.getRole() == User.Role.ROLE_HR || 
                             user.getRole() == User.Role.ROLE_MANAGER ||
                             user.getRole() == User.Role.ROLE_TEAM_LEADER;

        List<PerformanceReview> reviews;
        if (isPrivileged) {
            reviews = service.getAllPerformanceReviews();
        } else {
            UUID employeeId = user.getEmployee() != null ? user.getEmployee().getId() : null;
            if (employeeId != null) {
                reviews = service.getPerformanceReviewsByEmployeeId(employeeId);
            } else {
                reviews = List.of();
            }
        }
        
        return ResponseEntity.ok(ApiResponse.success(reviews, "Performance reviews fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PerformanceReview>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.getPerformanceReviewById(id), "Performance review fetched successfully"));
    }

    @GetMapping("/metrics")
    public ResponseEntity<ApiResponse<List<EmployeePerformanceMetrics>>> getMetrics(
            @RequestParam(required = false) String month) {
        return ResponseEntity.ok(ApiResponse.success(service.getPerformanceMetrics(month), "Performance metrics fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Object>> create(@RequestBody PerformanceReview review) {
        if (review.getEmployeeName() == null || review.getEmployeeName().trim().isEmpty() || "All employees".equalsIgnoreCase(review.getEmployeeName())) {
            List<PerformanceReview> saved = service.createBulkPerformanceReviews(review);
            return ResponseEntity.ok(ApiResponse.success(saved, "Bulk performance reviews created successfully"));
        } else {
            PerformanceReview saved = service.createPerformanceReview(review);
            return ResponseEntity.ok(ApiResponse.success(saved, "Performance review created successfully"));
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<PerformanceReview>> update(@PathVariable UUID id, @RequestBody PerformanceReview review) {
        PerformanceReview updated = service.updatePerformanceReview(id, review);
        return ResponseEntity.ok(ApiResponse.success(updated, "Performance review updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.deletePerformanceReview(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Performance review deleted successfully"));
    }

    @PostMapping("/{id}/reminder")
    public ResponseEntity<ApiResponse<Void>> sendReminder(@PathVariable UUID id) {
        service.sendPerformanceReminder(id);
        auditLogService.log("ACTION", "PERFORMANCE", "Sent performance reminder for review ID: " + id);
        return ResponseEntity.ok(ApiResponse.success(null, "Reminder sent successfully"));
    }
}
