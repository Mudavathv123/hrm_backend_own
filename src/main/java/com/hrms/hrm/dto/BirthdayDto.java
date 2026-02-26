package com.hrms.hrm.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BirthdayDto {

    private UUID employeeId;
    private String firstName;
    private String lastName;
    private String employeeCode;
    private String dateOfBirth;
    
    private boolean todayBirthday;
    private int daysRemaining;


}
