package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.model.PerformanceReview;
import com.hrms.hrm.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hrms/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PerformanceReview>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllPerformanceReviews(), "Performance reviews fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PerformanceReview>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.getPerformanceReviewById(id), "Performance review fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PerformanceReview>> create(@RequestBody PerformanceReview review) {
        return ResponseEntity.ok(ApiResponse.success(service.createPerformanceReview(review), "Performance review created successfully"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<PerformanceReview>> update(@PathVariable UUID id, @RequestBody PerformanceReview review) {
        return ResponseEntity.ok(ApiResponse.success(service.updatePerformanceReview(id, review), "Performance review updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.deletePerformanceReview(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Performance review deleted successfully"));
    }

    @PostMapping("/{id}/reminder")
    public ResponseEntity<ApiResponse<Void>> sendReminder(@PathVariable UUID id) {
        service.sendPerformanceReminder(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Reminder sent successfully"));
    }
}
