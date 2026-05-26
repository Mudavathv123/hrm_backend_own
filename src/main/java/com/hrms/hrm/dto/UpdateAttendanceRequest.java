package com.hrms.hrm.dto;


import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class UpdateAttendanceRequest {

    private UUID employeeId;
    private LocalDate date;

    private LocalTime checkInTime;
    private LocalTime checkOutTime;

    private String status;
    private String password;
}
