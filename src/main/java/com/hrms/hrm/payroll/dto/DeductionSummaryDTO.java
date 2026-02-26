package com.hrms.hrm.payroll.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DeductionSummaryDTO {

    private String deductionType;
    private BigDecimal totalAmount;

}
