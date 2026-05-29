package com.hrms.hrm.payroll.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class PayrollDetailsResponse {

    private UUID payrollId;
    private UUID employeeId;


    private int month;
    private int year;

    private Earnings earnings;
    private Deductions deductions;

    private BigDecimal grossSalary;
    private BigDecimal netSalary;

    private String status;

    private String bankName;
    private String bankAccountNumber;
    private String ifscCode;
    private String uanNumber;

    private int totalWorkingDays;

    private int workingDays;

    private int presentDays;

    private int paidLeaveDays;

    private int unpaidLeaveDays;

    private int paidDays;

    private int lopDays;


    @Data
    public static class Earnings {
        private BigDecimal basic;
        private BigDecimal hra;
        private BigDecimal allowance;
    }

    @Data
    public static class Deductions {
        private BigDecimal tax;
        private BigDecimal pf;
        private BigDecimal lossOfPay;
        private BigDecimal total;
    }
}
