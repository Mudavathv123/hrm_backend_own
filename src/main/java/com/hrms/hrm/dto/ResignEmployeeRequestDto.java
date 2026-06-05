package com.hrms.hrm.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data
public class ResignEmployeeRequestDto {
    private UUID employeeId;
<<<<<<< HEAD
    private LocalDate lastWorkingDay;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private LocalDate resignationDate;
    private String reason;
}
