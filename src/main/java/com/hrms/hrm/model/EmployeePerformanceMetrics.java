package com.hrms.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeePerformanceMetrics {
    private UUID employeeId;
    private String employeeName;
    private String employeeAvatar;
    private String department;
    private String title;

    // Current Month Metrics
    private Double currentMonthScore; 
    private Double currentMonthAttendanceScore;
    private Double currentMonthTaskScore;
    private Double currentMonthEodScore;
    private String currentMonthRemarks;

    // Project Metrics
    private Double currentMonthProjectScore;
    private Double overallProjectScore;

    // Overall Metrics
    private Double overallScore;
    private Double overallAttendanceScore;
    private Double overallTaskScore;
    private Double overallEodScore;
    private String overallRemarks;
    
    // Global Goals
    private Integer goalsCompleted;
    private Integer goalsTotal;
}
