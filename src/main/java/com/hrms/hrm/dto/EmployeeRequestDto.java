package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeeRequestDto {

    private String employeeId;
    private String firstName;
    private String lastName;
    private String designation;
    private String email;
    private String phone;
<<<<<<< HEAD
    private String gender;
=======
    private Double salary;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private String address;
    private LocalDate joiningDate;
    private LocalDate dateOfBirth;
    private String departmentName;

    private String password;
    private String role;
}
