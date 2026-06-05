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
public class EmployeeResponseDto {

    private UUID id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String designation;
    private String email;
    private String phone;
<<<<<<< HEAD
    private String gender;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private String address;
    private String avatar;
    private LocalDate joiningDate;
    private LocalDate dateOfBirth;
<<<<<<< HEAD
    private LocalDate resignationDate;
    private String resignationReason;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private String departmentName;
    private Boolean isActive;
}
