package com.hrms.hrm.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class TypingPayload {

    private UUID employeeId;

    private String employeeName;

}