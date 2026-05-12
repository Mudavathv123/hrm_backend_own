package com.hrms.hrm.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateRoomRequest {

    private String roomName;

    private UUID createdByEmployeeId;
    // PRIVATE / GROUP
    private String roomType;

    private List<UUID> memberEmployeeIds;

}