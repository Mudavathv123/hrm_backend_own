package com.hrms.hrm.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ChatRoomResponseDto {

    private UUID id;

    private String roomName;

    private String roomType;

    private UUID createdByEmployeeId;

    private LocalDateTime createdAt;

    private Boolean active;

    private List<ChatParticipantResponseDto> participants;
}
