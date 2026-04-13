package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "offboarding_cases")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OffboardingCase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    @Column(name = "last_working_day")
    private LocalDate lastWorkingDay;

    @Column(name = "manager")
    private String manager;

    @Column(name = "stage")
    private String stage;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(name = "completion")
    private Integer completion;

    @Column(name = "tasks_pending")
    private Integer tasksPending;

    @Column(name = "asset_status")
    private String assetStatus;

    @Column(name = "clearance_status")
    private String clearanceStatus;

    @Column(name = "next_action")
    private String nextAction;
}
