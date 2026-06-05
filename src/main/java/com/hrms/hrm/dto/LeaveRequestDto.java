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
public class LeaveRequestDto {

    private UUID employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String leaveType;
    private String reason;
<<<<<<< HEAD
    private String halfDayType;
//    private Boolean halfDay;


=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}

