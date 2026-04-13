package com.hrms.hrm.repository;

import com.hrms.hrm.model.OnboardingPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OnboardingPlanRepository extends JpaRepository<OnboardingPlan, UUID> {
}
