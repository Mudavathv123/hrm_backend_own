package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeeklySummaryDto {

    private int present;
    private int absent;
    private int late;
    private int holidays;
    private int halfDay;
    private int leave;
    private int weekends;
    private int workingDays;
    private double payableDays;

    public void add(WeeklySummaryDto other) {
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
