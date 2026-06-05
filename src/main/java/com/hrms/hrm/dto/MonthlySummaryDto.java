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
<<<<<<< HEAD
    private int absent;
    private int late;
    private int holidays;
    private int halfDay;
    private int leave;
    private int weekends;
    private int workingDays;
    private double payableDays;
=======
    private int halfDay;
    private int leave;
    private int weekend;
    private int payableDays;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    public void add(MonthlySummaryDto other) {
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
