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
@Table(name = "performance_reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReview {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "employee_id")
    private UUID employeeId;

    @Column(name = "employee_avatar")
    private String employeeAvatar;

    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    @Column(name = "reviewer")
    private String reviewer;

    @Column(name = "review_type")
    private String reviewType;

    @Column(name = "cycle")
    private String cycle;

    @Column(name = "status")
    private String status;

    @Column(name = "overall_score")
    private Double overallScore;

    @Column(name = "goals_completed")
    private Integer goalsCompleted;

    @Column(name = "goals_total")
    private Integer goalsTotal;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Column(name = "manager_comments", length = 1000)
    private String managerComments;

    @Column(name = "calibration_status")
    private String calibrationStatus;

    @Column(name = "attendance_score")
    private Double attendanceScore;

    @Column(name = "tasks_score")
    private Double tasksScore;

    @Column(name = "eod_score")
    private Double eodScore;

    @Column(name = "project_score")
    private Double projectScore;

    @Column(name = "attendance_remarks", length = 500)
    private String attendanceRemarks;

    @Column(name = "tasks_remarks", length = 500)
    private String tasksRemarks;

    @Column(name = "eod_remarks", length = 500)
    private String eodRemarks;

    @Column(name = "project_remarks", length = 500)
    private String projectRemarks;

    @ElementCollection
    @CollectionTable(name = "performance_review_strengths", joinColumns = @JoinColumn(name = "review_id"))
    @Column(name = "strength")
    private List<String> strengths;

    @ElementCollection
    @CollectionTable(name = "performance_review_focus_areas", joinColumns = @JoinColumn(name = "review_id"))
    @Column(name = "focus_area")
    private List<String> focusAreas;
}
