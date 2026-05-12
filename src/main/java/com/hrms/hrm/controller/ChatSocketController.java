package com.hrms.hrm.controller;


import com.hrms.hrm.dto.SeenPayload;
import com.hrms.hrm.dto.TypingPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat/{roomId}/typing")
    public void typing(
            @DestinationVariable Long roomId,
            TypingPayload payload
    ) {

        messagingTemplate.convertAndSend(
                "/topic/chat/" + roomId + "/typing",
                payload
        );
    }

    @MessageMapping("/chat/{roomId}/stop-typing")
    public void stopTyping(
            @DestinationVariable Long roomId,
            TypingPayload payload
    ) {

        messagingTemplate.convertAndSend(
                "/topic/chat/" + roomId + "/stop-typing",
                payload
        );
    }

    @MessageMapping("/chat/{roomId}/seen")
    public void seen(
            @DestinationVariable Long roomId,
            SeenPayload payload
    ) {

        messagingTemplate.convertAndSend(
                "/topic/chat/" + roomId + "/seen",
                payload
        );
    }
}