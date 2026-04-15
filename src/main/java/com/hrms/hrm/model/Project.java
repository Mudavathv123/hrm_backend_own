package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "owner")
    private String owner;

    @Column(name = "department")
    private String department;

    @Column(name = "phase")
    private String phase;

    @Column(name = "progress")
    private Integer progress;

    @Column(name = "health")
    private String health;

    @Column(name = "budget_used")
    private Double budgetUsed;

    @Column(name = "team_size")
    private Integer teamSize;

    @Column(name = "deadline")
    private LocalDate deadline;

    @Column(name = "priority")
    private String priority;

    @Column(name = "risk_notes", length = 1000)
    private String riskNotes;

    @Column(name = "next_milestone")
    private String nextMilestone;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "project_assignments",
        joinColumns = @JoinColumn(name = "project_id"),
        inverseJoinColumns = @JoinColumn(name = "employee_id")
    )
    private java.util.List<Employee> assignedEmployees;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "project_updates", joinColumns = @JoinColumn(name = "project_id"))
    @Column(name = "update_text", length = 1000)
    private java.util.List<String> recentUpdates;
}
