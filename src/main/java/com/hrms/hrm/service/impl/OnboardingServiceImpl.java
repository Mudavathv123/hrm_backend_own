package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.OnboardingPlan;
import com.hrms.hrm.repository.OnboardingPlanRepository;
import com.hrms.hrm.service.OnboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OnboardingServiceImpl implements OnboardingService {

    @Autowired
    private OnboardingPlanRepository repository;

    @Override
    public List<OnboardingPlan> getAllOnboardingPlans() {
        return repository.findAll();
    }

    @Override
    public OnboardingPlan getOnboardingPlanById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Onboarding Plan not found"));
    }

    @Override
    @Transactional
    public OnboardingPlan createOnboardingPlan(OnboardingPlan plan) {
        return repository.save(plan);
    }

    @Override
    @Transactional
    public OnboardingPlan updateOnboardingPlan(UUID id, OnboardingPlan planDetails) {
        OnboardingPlan existing = getOnboardingPlanById(id);
        existing.setCandidateName(planDetails.getCandidateName());
        existing.setRole(planDetails.getRole());
        existing.setStartDate(planDetails.getStartDate());
        existing.setBuddy(planDetails.getBuddy());
        existing.setHiringManager(planDetails.getHiringManager());
        existing.setStage(planDetails.getStage());
        existing.setCompletion(planDetails.getCompletion());
        existing.setDocumentsReady(planDetails.getDocumentsReady());
        existing.setNextAction(planDetails.getNextAction());
        existing.setChecklist(planDetails.getChecklist());
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void deleteOnboardingPlan(UUID id) {
        repository.deleteById(id);
    }
}
