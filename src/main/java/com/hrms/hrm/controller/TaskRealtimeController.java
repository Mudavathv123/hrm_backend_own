package com.hrms.hrm.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class TaskRealtimeController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/task/{taskId}/typing")
    public void typing(
            @DestinationVariable UUID taskId,
            Map<String, String> payload
    ) {

        messagingTemplate.convertAndSend(
                "/topic/task/" + taskId + "/typing",
                payload
        );
    }

    @MessageMapping("/task/{taskId}/stop-typing")
    public void stopTyping(
            @DestinationVariable UUID taskId,
            Map<String, String> payload
    ) {

        messagingTemplate.convertAndSend(
                "/topic/task/" + taskId + "/stop-typing",
                payload
        );
    }

    @MessageMapping("/task/{taskId}/seen")
    public void seen(
            @DestinationVariable UUID taskId,
            Map<String, String> payload
    ) {

        messagingTemplate.convertAndSend(
                "/topic/task/" + taskId + "/seen",
                payload
        );
    }
}