package com.hrms.hrm.service;


import com.hrms.hrm.dto.ChatMessageRequest;
import com.hrms.hrm.dto.CreateRoomRequest;
import com.hrms.hrm.dto.EditMessageRequest;
import com.hrms.hrm.dto.ReactionRequestDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface ChatService {

    Object createRoom(CreateRoomRequest request);

    Object getRooms(String email);

    Object getOrCreateDirectRoom(UUID otherEmployeeId, String email);

    Object getMessages(UUID roomId);

    Object updateRoom(UUID roomId, CreateRoomRequest request);

    void deleteRoom(UUID roomId);

    Object sendMessage(
            UUID roomId,
            ChatMessageRequest request,
            MultipartFile[] attachments
    );

    Object editMessage(
            UUID messageId,
            EditMessageRequest request
    );

    Object deleteMessage(UUID messageId);

    Object reactToMessage(UUID messageId, ReactionRequestDto request, String email);

}
