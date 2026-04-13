package com.hrms.hrm.util;

import com.hrms.hrm.model.*;
import com.hrms.hrm.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final PerformanceReviewRepository performanceRepo;
    private final ProjectRepository projectRepo;
    private final OnboardingPlanRepository onboardingRepo;
    private final OffboardingCaseRepository offboardingRepo;
    private final EmployeeRepository employeeRepo;

    @Override
    public void run(String... args) {
        if (employeeRepo.count() == 0) {
            log.info("No employees found. Please add employees via UI or CSV before HRMS features can be seeded.");
            return;
        }

        if (performanceRepo.count() == 0) {
            seedPerformance();
        }

        if (projectRepo.count() == 0) {
            seedProjects();
        }

        if (onboardingRepo.count() == 0) {
            seedOnboarding();
        }

        if (offboardingRepo.count() == 0) {
            seedOffboarding();
        }
    }

    private void seedPerformance() {
        Employee emp = employeeRepo.findAll().get(0);
        PerformanceReview review = new PerformanceReview();
        review.setEmployeeName(emp.getFirstName() + " " + emp.getLastName());
        review.setReviewer("Admin User");
        review.setReviewType("Quarterly Review");
        review.setCycle("Q2 2026");
        review.setStatus("Completed");
        review.setOverallScore(4.5);
        review.setGoalsCompleted(7);
        review.setGoalsTotal(8);
        review.setManagerComments("Excellent performance in Q2. Strong ownership of technical tasks.");
        review.setCalibrationStatus("Top Performer");
        review.setStrengths(Arrays.asList("Technical Leadership", "Problem Solving"));
        review.setFocusAreas(Arrays.asList("Mentoring"));
        performanceRepo.save(review);
        log.info("Seeded Performance Reviews");
    }

    private void seedProjects() {
        Project project = new Project();
        project.setName("HR Portal Modernization");
        project.setOwner("Admin User");
        project.setDepartment("Engineering");
        project.setPhase("Execution");
        project.setProgress(65);
        project.setHealth("On Track");
        project.setBudgetUsed(45.0);
        project.setTeamSize(5);
        project.setDeadline(LocalDate.now().plusMonths(2));
        project.setPriority("High");
        project.setRiskNotes("Resource constraints in QA team.");
        project.setNextMilestone("Backend API Completion");
        projectRepo.save(project);
        log.info("Seeded Projects");
    }

    private void seedOnboarding() {
        OnboardingPlan plan = new OnboardingPlan();
        plan.setCandidateName("Sarah Jenkins");
        plan.setRole("Product Manager");
        plan.setStartDate(LocalDate.now().plusDays(5));
        plan.setBuddy("John Doe");
        plan.setHiringManager("Meera Nair");
        plan.setStage("Pre-boarding");
        plan.setCompletion(20);
        plan.setDocumentsReady(true);
        plan.setNextAction("Send welcome kit");
        plan.setChecklist(Arrays.asList("Employee profile created", "Work email activated"));
        onboardingRepo.save(plan);
        log.info("Seeded Onboarding Plans");
    }

    private void seedOffboarding() {
        OffboardingCase offCase = new OffboardingCase();
        offCase.setEmployeeName("Robert Smith");
        offCase.setLastWorkingDay(LocalDate.now().plusDays(15));
        offCase.setManager("Meera Nair");
        offCase.setStage("Knowledge Transfer");
        offCase.setRiskLevel("Medium");
        offCase.setCompletion(40);
        offCase.setTasksPending(5);
        offCase.setAssetStatus("Pending");
        offCase.setClearanceStatus("In Progress");
        offCase.setNextAction("Review documentation");
        offboardingRepo.save(offCase);
        log.info("Seeded Offboarding Cases");
    }
}
