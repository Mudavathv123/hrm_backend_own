package com.hrms.hrm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LeaveBalanceDto {

    private double  totalCasual;
    private double usedCasual;
    private double  remainingCasual;

    private int totalSick;
    private double usedSick;
    private double remainingSick;

    private double casualPerMonth;
}