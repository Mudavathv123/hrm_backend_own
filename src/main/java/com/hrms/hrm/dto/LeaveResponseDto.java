package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LeaveResponseDto {

    private UUID id;
    private UUID employeeId;
    private String employeeCode;
    private String employeeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String leaveType;
<<<<<<< HEAD
    private double  days;
=======
    private int days;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private String status;
    private String reason;
    private String managerComment;
    private LocalDate appliedOn;
    private LocalDate actionOn;
<<<<<<< HEAD
    private String actionByName;
    private String halfDayType;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
