package com.hrms.hrm.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class EmployeeTodayDto {

    private String employeeId;
    private String firstName;
    private String lastName;
    private String profileImage;

    private LocalDate date;
    private String status;

    private String checkInTime;
    private String checkOutTime;
}