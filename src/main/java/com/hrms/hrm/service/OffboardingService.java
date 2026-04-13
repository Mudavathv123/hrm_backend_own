package com.hrms.hrm.service;

import com.hrms.hrm.model.OffboardingCase;

import java.util.List;
import java.util.UUID;

public interface OffboardingService {
    List<OffboardingCase> getAllOffboardingCases();
    OffboardingCase getOffboardingCaseById(UUID id);
    OffboardingCase createOffboardingCase(OffboardingCase caseDetails);
    OffboardingCase updateOffboardingCase(UUID id, OffboardingCase caseDetails);
    void deleteOffboardingCase(UUID id);
}
