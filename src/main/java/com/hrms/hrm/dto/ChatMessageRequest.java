package com.hrms.hrm.dto;


import lombok.Data;

import java.util.UUID;

@Data
public class ChatMessageRequest {

    private String message;

    private UUID senderEmployeeId;

    private UUID replyToMessageId;

}