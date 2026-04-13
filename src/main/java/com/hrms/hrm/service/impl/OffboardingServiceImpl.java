package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.OffboardingCase;
import com.hrms.hrm.repository.OffboardingCaseRepository;
import com.hrms.hrm.service.OffboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OffboardingServiceImpl implements OffboardingService {

    @Autowired
    private OffboardingCaseRepository repository;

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
        return repository.save(caseDetails);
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
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void deleteOffboardingCase(UUID id) {
        repository.deleteById(id);
    }
}
