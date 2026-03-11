package com.hrms.hrm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LeaveBalanceDto {

    private double  totalCasual;
    private int usedCasual;
    private double  remainingCasual;

    private int totalSick;
    private int usedSick;
    private int remainingSick;

    private double casualPerMonth;
}