package com.hrms.hrm.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ChatParticipantResponseDto {

    private UUID id;

    private UUID employeeId;

    private String employeeName;

    private Boolean admin;

    private LocalDateTime joinedAt;
}
