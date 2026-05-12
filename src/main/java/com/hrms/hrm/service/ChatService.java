package com.hrms.hrm.service;


import com.hrms.hrm.dto.ChatMessageRequest;
import com.hrms.hrm.dto.CreateRoomRequest;
import com.hrms.hrm.dto.EditMessageRequest;
import org.springframework.web.multipart.MultipartFile;

public interface ChatService {

    Object createRoom(CreateRoomRequest request);

    Object getRooms();

    Object getMessages(Long roomId);

    Object sendMessage(
            Long roomId,
            ChatMessageRequest request,
            MultipartFile[] attachments
    );

    Object editMessage(
            Long messageId,
            EditMessageRequest request
    );

    void deleteMessage(Long messageId);
}