package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.model.OffboardingCase;
import com.hrms.hrm.service.OffboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hrms/offboarding")
@RequiredArgsConstructor
public class OffboardingController {

    private final OffboardingService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<OffboardingCase>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllOffboardingCases(), "Offboarding cases fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OffboardingCase>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(service.getOffboardingCaseById(id), "Offboarding case fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OffboardingCase>> create(@RequestBody OffboardingCase caseDetails) {
        return ResponseEntity.ok(ApiResponse.success(service.createOffboardingCase(caseDetails), "Offboarding case created successfully"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<OffboardingCase>> update(@PathVariable UUID id, @RequestBody OffboardingCase caseDetails) {
        return ResponseEntity.ok(ApiResponse.success(service.updateOffboardingCase(id, caseDetails), "Offboarding case updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.deleteOffboardingCase(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Offboarding case deleted successfully"));
    }
}
