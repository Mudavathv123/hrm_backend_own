package com.hrms.hrm.payroll.dto;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class PayrollHistoryResponseDto {

    private UUID payrollId;
    private UUID employeeId;

    private int month;
    private int year;

    private BigDecimal grossSalary;
    private BigDecimal netSalary;

    private String status;

    private String approvedByName;
    private LocalDateTime approvedAt;

    private String firstName;
    private String lastName;
    private String designation;
    private String department;
    private String employeeCode;
    private String email;
}
