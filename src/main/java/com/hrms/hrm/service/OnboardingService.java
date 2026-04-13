package com.hrms.hrm.service;

import com.hrms.hrm.model.OnboardingPlan;

import java.util.List;
import java.util.UUID;

public interface OnboardingService {
    List<OnboardingPlan> getAllOnboardingPlans();
    OnboardingPlan getOnboardingPlanById(UUID id);
    OnboardingPlan createOnboardingPlan(OnboardingPlan plan);
    OnboardingPlan updateOnboardingPlan(UUID id, OnboardingPlan plan);
    void deleteOnboardingPlan(UUID id);
}
