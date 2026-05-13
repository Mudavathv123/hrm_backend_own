package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReactionDto {

    private UUID id;

    private UUID commentId;

    private UUID employeeId;

    private UUID taskId;

    private String emoji;

    private String employeeName;
}