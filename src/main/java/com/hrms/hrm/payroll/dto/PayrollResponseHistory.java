package com.hrms.hrm.payroll.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class PayrollResponseHistory {

    private UUID payrollId;
    private UUID employeeId;

    private int month;
    private int year;

    private BigDecimal netSalary;
    private BigDecimal grossSalary;

    private String status;

    private String approvedByName;
    private LocalDateTime approvedAt;

    private LocalDateTime generatedAt;
}