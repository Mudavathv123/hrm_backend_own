package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LeaveActionRequestDto {

    private String action;
    private String comment;

    private UUID actorEmployeeId;
<<<<<<< HEAD

    private Boolean overrideAttendance;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
