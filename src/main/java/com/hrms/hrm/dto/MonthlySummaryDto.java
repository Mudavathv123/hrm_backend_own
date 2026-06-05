package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MonthlySummaryDto {
    private int present;
    private int absent;
    private int late;
    private int holidays;
    private int halfDay;
    private int leave;
    private int weekends;
    private int workingDays;
    private double payableDays;

    public void add(MonthlySummaryDto other) {
        this.present += other.getPresent();
        this.halfDay += other.getHalfDay();
        this.absent += other.getAbsent();
        this.late += other.getLate();
        this.holidays += other.getHolidays();
        this.leave += other.getLeave();
        this.weekends += other.getWeekends();
        this.workingDays += other.getWorkingDays();
        this.payableDays += other.getPayableDays();
    }

}
