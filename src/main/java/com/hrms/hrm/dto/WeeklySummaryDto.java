package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
<<<<<<< HEAD
import lombok.Builder;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
<<<<<<< HEAD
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
=======
public class WeeklySummaryDto {

    private int present;
    private int halfDay;
    private int leave;
    private int weekend;
    private int payableDays;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    public void add(WeeklySummaryDto other) {
        this.present += other.getPresent();
        this.halfDay += other.getHalfDay();
<<<<<<< HEAD
        this.absent += other.getAbsent();
        this.late += other.getLate();
        this.holidays += other.getHolidays();
        this.leave += other.getLeave();
        this.weekends += other.getWeekends();
        this.workingDays += other.getWorkingDays();
=======
        this.leave += other.getLeave();
        this.weekend += other.getWeekend();
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        this.payableDays += other.getPayableDays();
    }
}
