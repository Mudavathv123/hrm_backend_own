package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskCommentResponseDto {

    private UUID id;

    private String message;

    private String messageFormat;

    private String role;

    private String type;

    private Instant createdAt;

    private String employeeName;

    private UUID employeeId;

    private UUID receiverEmployeeId;

    private UUID taskId;

    private Boolean seen;

    private Boolean edited;

    private ReplyCommentDto replyTo;

    private List<FileAttachmentDto> attachments;

    private List<ReactionDto> reactions;
}
