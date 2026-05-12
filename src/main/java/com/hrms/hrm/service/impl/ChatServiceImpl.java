package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.ChatMessageRequest;
import com.hrms.hrm.dto.CreateRoomRequest;
import com.hrms.hrm.dto.EditMessageRequest;
import com.hrms.hrm.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public Object createRoom(CreateRoomRequest request) {

        Map<String, Object> response = new HashMap<>();

        response.put("message", "Room created successfully");
        response.put("roomName", request.getRoomName());
        response.put("roomType", request.getRoomType());
        response.put("members", request.getMemberEmployeeIds());

        return response;
    }

    @Override
    public Object getRooms() {

        return Collections.emptyList();
    }

    @Override
    public Object getMessages(Long roomId) {

        return Collections.emptyList();
    }

    @Override
    public Object sendMessage(
            Long roomId,
            ChatMessageRequest request,
            MultipartFile[] attachments
    ) {

        Map<String, Object> message = new HashMap<>();

        message.put("roomId", roomId);
        message.put("message", request.getMessage());
        message.put("senderEmployeeId", request.getSenderEmployeeId());
        message.put("createdAt", LocalDateTime.now());
        message.put("edited", false);

        // websocket realtime push
        messagingTemplate.convertAndSend(
                "/topic/chat/" + roomId,
                message
        );

        return message;
    }

    @Override
    public Object editMessage(
            Long messageId,
            EditMessageRequest request
    ) {

        Map<String, Object> response = new HashMap<>();

        response.put("messageId", messageId);
        response.put("message", request.getMessage());
        response.put("edited", true);

        return response;
    }

    @Override
    public void deleteMessage(Long messageId) {

        messagingTemplate.convertAndSend(
                "/topic/chat/delete",
                messageId
        );
    }
}