package com.hrms.hrm.dto;
 
import com.hrms.hrm.model.AttendanceBreak;


import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
public class MonthlyAttendanceRequest {

    private UUID employeeId;
    private int year;
    private int month;

    private List<DailyAttendanceDto> records;

    @Data
    public static class DailyAttendanceDto {
        private LocalDate date;
        private LocalTime checkIn;
        private LocalTime checkOut;
        private String status;
        private LocalTime breakStart;
        private LocalTime breakEnd;
        private AttendanceBreak.BreakType breakType;
    }
}