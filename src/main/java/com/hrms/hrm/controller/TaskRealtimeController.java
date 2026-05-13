package com.hrms.hrm.controller;


import com.hrms.hrm.model.TaskComment;
import com.hrms.hrm.repository.TaskCommentRepository;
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
    private final TaskCommentRepository taskCommentRepository;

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

        UUID commentId =
                UUID.fromString(payload.get("commentId"));

        TaskComment comment =
                taskCommentRepository.findById(commentId)
                        .orElseThrow();

        comment.setSeen(true);

        taskCommentRepository.save(comment);

        messagingTemplate.convertAndSend(
                "/topic/task/" + taskId + "/seen",
                payload
        );
    }
}
