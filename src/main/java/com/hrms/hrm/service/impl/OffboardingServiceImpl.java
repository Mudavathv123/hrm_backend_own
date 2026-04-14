package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.OffboardingCase;
import com.hrms.hrm.repository.OffboardingCaseRepository;
import com.hrms.hrm.service.OffboardingService;
import com.hrms.hrm.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OffboardingServiceImpl implements OffboardingService {

    @Autowired
    private OffboardingCaseRepository repository;

    @Autowired
    private AuditLogService auditLogService;

    @Override
    public List<OffboardingCase> getAllOffboardingCases() {
        return repository.findAll();
    }

    @Override
    public OffboardingCase getOffboardingCaseById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Offboarding Case not found"));
    }

    @Override
    @Transactional
    public OffboardingCase createOffboardingCase(OffboardingCase caseDetails) {
        OffboardingCase saved = repository.save(caseDetails);
        auditLogService.log("CREATE", "OFFBOARDING", "Created offboarding case for " + saved.getEmployeeName());
        return saved;
    }

    @Override
    @Transactional
    public OffboardingCase updateOffboardingCase(UUID id, OffboardingCase caseDetails) {
        OffboardingCase existing = getOffboardingCaseById(id);
        existing.setEmployeeName(caseDetails.getEmployeeName());
        existing.setLastWorkingDay(caseDetails.getLastWorkingDay());
        existing.setManager(caseDetails.getManager());
        existing.setStage(caseDetails.getStage());
        existing.setRiskLevel(caseDetails.getRiskLevel());
        existing.setCompletion(caseDetails.getCompletion());
        existing.setTasksPending(caseDetails.getTasksPending());
        existing.setAssetStatus(caseDetails.getAssetStatus());
        existing.setClearanceStatus(caseDetails.getClearanceStatus());
        existing.setNextAction(caseDetails.getNextAction());
        OffboardingCase saved = repository.save(existing);
        auditLogService.log("UPDATE", "OFFBOARDING", "Updated offboarding case for " + saved.getEmployeeName() + " (Stage: " + saved.getStage() + ")");
        return saved;
    }

    @Override
    @Transactional
    public void deleteOffboardingCase(UUID id) {
        OffboardingCase offboardingCase = getOffboardingCaseById(id);
        repository.deleteById(id);
        auditLogService.log("DELETE", "OFFBOARDING", "Deleted offboarding case for " + offboardingCase.getEmployeeName());
    }
}
