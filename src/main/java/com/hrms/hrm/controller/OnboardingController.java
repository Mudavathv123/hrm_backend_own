package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.model.OnboardingPlan;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.service.OnboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hrms/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingService service;
    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<OnboardingPlan>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllOnboardingPlans(), "Onboarding plans fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OnboardingPlan>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.getOnboardingPlanById(id), "Onboarding plan fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OnboardingPlan>> create(@RequestBody OnboardingPlan plan) {
        OnboardingPlan saved = service.createOnboardingPlan(plan);
        auditLogService.log("CREATE", "ONBOARDING", "Created onboarding plan for: " + saved.getCandidateName());
        return ResponseEntity.ok(ApiResponse.success(saved, "Onboarding plan created successfully"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<OnboardingPlan>> update(@PathVariable UUID id, @RequestBody OnboardingPlan plan) {
        OnboardingPlan updated = service.updateOnboardingPlan(id, plan);
        auditLogService.log("UPDATE", "ONBOARDING", "Updated onboarding plan for: " + updated.getCandidateName());
        return ResponseEntity.ok(ApiResponse.success(updated, "Onboarding plan updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.deleteOnboardingPlan(id);
        auditLogService.log("DELETE", "ONBOARDING", "Deleted onboarding plan with ID: " + id);
        return ResponseEntity.ok(ApiResponse.success(null, "Onboarding plan deleted successfully"));
    }
}
