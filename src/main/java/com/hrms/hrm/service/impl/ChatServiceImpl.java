package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.*;
import com.hrms.hrm.model.*;
import com.hrms.hrm.repository.*;
import com.hrms.hrm.service.ChatService;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

        private final ChatRoomRepository chatRoomRepository;

        private final ChatMessageRepository chatMessageRepository;

        private final ChatParticipantRepository participantRepository;

        private final SimpMessagingTemplate messagingTemplate;

        @Override
        public Object createRoom(
                        CreateRoomRequest request) {

                ChatRoom room = ChatRoom.builder()
                                .roomName(
                                                request.getRoomName())
                                .roomType(
                                                request.getRoomType())
                                .createdByEmployeeId(
                                                request.getCreatedByEmployeeId())
                                .createdAt(
                                                LocalDateTime.now())
                                .build();

                ChatRoom savedRoom = chatRoomRepository.save(room);

                for (UUID employeeId : request.getMemberEmployeeIds()) {

                        ChatParticipant participant = ChatParticipant.builder()
                                        .room(savedRoom)
                                        .employeeId(employeeId)
                                        .admin(false)
                                        .joinedAt(
                                                        LocalDateTime.now())
                                        .build();

                        participantRepository.save(
                                        participant);
                }

                return savedRoom;
        }

        @Override
        public Object getRooms() {

                return chatRoomRepository.findAll();
        }

        @Override
        public Object getMessages(UUID roomId) {

                return chatMessageRepository
                                .findByRoomIdOrderByCreatedAtAsc(
                                                roomId);
        }

        @Override
        public Object sendMessage(
                        UUID roomId,
                        ChatMessageRequest request,
                        MultipartFile[] attachments) {

                ChatRoom room = chatRoomRepository.findById(roomId)
                                .orElseThrow();

                ChatMessage message = ChatMessage.builder()
                                .room(room)
                                .senderEmployeeId(
                                                request.getSenderEmployeeId())
                                .senderName(
                                                request.getSenderName())
                                .message(
                                                request.getMessage())
                                .createdAt(
                                                LocalDateTime.now())
                                .build();

                ChatMessage saved = chatMessageRepository.save(
                                message);

                messagingTemplate.convertAndSend(
                                "/topic/chat/" + roomId,
                                saved);

                return saved;
        }

        @Override
        public Object editMessage(
                        UUID messageId,
                        EditMessageRequest request) {

                ChatMessage message = chatMessageRepository.findById(
                                messageId).orElseThrow();

                message.setMessage(
                                request.getMessage());

                message.setEdited(true);

                message.setEditedAt(
                                LocalDateTime.now());

                return chatMessageRepository.save(
                                message);
        }

        @Override
        public void deleteMessage(
                        UUID messageId) {

                ChatMessage message = chatMessageRepository.findById(
                                messageId).orElseThrow();

                message.setDeleted(true);

                message.setMessage(
                                "This message was deleted");

                chatMessageRepository.save(
                                message);

                messagingTemplate.convertAndSend(
                                "/topic/chat/delete",
                                messageId);
        }
}
