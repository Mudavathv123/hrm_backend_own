package com.hrms.hrm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateRoomRequest {

    @NotBlank(message = "Room name is required")
    private String roomName;

    @NotNull(message = "Creator employee id is required")
    private UUID createdByEmployeeId;

    // PRIVATE / GROUP
    @NotBlank(message = "Room type is required")
    private String roomType;

    @NotEmpty(message = "At least one room member is required")
    private List<UUID> memberEmployeeIds;

}
