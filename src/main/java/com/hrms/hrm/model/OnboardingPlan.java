package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "onboarding_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "candidate_name", nullable = false)
    private String candidateName;

    @Column(name = "role")
    private String role;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "buddy")
    private String buddy;

    @Column(name = "hiring_manager")
    private String hiringManager;

    @Column(name = "stage")
    private String stage;

    @Column(name = "completion")
    private Integer completion;

    @Column(name = "documents_ready")
    private Boolean documentsReady;

    @Column(name = "next_action")
    private String nextAction;

    @ElementCollection
    @CollectionTable(name = "onboarding_checklists", joinColumns = @JoinColumn(name = "plan_id"))
    @Column(name = "item")
    private List<String> checklist;
}
