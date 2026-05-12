package com.hrms.hrm.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class SeenPayload {

    private UUID messageId;

    private UUID seenByEmployeeId;

}