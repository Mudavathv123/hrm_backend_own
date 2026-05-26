package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.ChatMessageRequest;
import com.hrms.hrm.dto.ChatParticipantResponseDto;
import com.hrms.hrm.dto.ChatRoomResponseDto;
import com.hrms.hrm.dto.CreateRoomRequest;
import com.hrms.hrm.dto.EditMessageRequest;
import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.dto.ReactionRequestDto;
import com.hrms.hrm.model.ChatAttachment;
import com.hrms.hrm.model.ChatMessage;
import com.hrms.hrm.model.ChatParticipant;
import com.hrms.hrm.model.ChatReaction;
import com.hrms.hrm.model.ChatRoom;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.ChatMessageRepository;
import com.hrms.hrm.repository.ChatParticipantRepository;
import com.hrms.hrm.repository.ChatReactionRepository;
import com.hrms.hrm.repository.ChatRoomRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.ChatService;
import com.hrms.hrm.service.FileStorageService;
import com.hrms.hrm.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

        private final ChatRoomRepository chatRoomRepository;

        private final ChatMessageRepository chatMessageRepository;

        private final ChatParticipantRepository participantRepository;

        private final ChatReactionRepository chatReactionRepository;

        private final EmployeeRepository employeeRepository;

        private final UserRepository userRepository;

        private final SimpMessagingTemplate messagingTemplate;

        private final FileStorageService fileStorageService;

        private final NotificationService notificationService;

        @Value("${app.base-url:http://localhost:8080}")
        private String baseUrl;

        @Override
        @Transactional
        public Object createRoom(CreateRoomRequest request) {

                Set<UUID> participantIds = new LinkedHashSet<>(
                                request.getMemberEmployeeIds() == null
                                                ? List.of()
                                                : request.getMemberEmployeeIds());

                if (request.getCreatedByEmployeeId() != null) {
                        participantIds.add(request.getCreatedByEmployeeId());
                }

                if (participantIds.isEmpty()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "At least one room member is required");
                }

                ChatRoom room = ChatRoom.builder()
                                .roomName(request.getRoomName())
                                .roomType(request.getRoomType())
                                .createdByEmployeeId(request.getCreatedByEmployeeId())
                                .createdAt(LocalDateTime.now())
                                .build();

                ChatRoom savedRoom = chatRoomRepository.save(room);
                List<ChatParticipant> savedParticipants = new ArrayList<>();

                for (UUID employeeId : participantIds) {
                        ChatParticipant participant = ChatParticipant.builder()
                                        .room(savedRoom)
                                        .employeeId(employeeId)
                                        .admin(employeeId.equals(request.getCreatedByEmployeeId()))
                                        .joinedAt(LocalDateTime.now())
                                        .build();

                        savedParticipants.add(participantRepository.save(participant));
                }

                savedRoom.setParticipants(savedParticipants);
                return toRoomResponse(savedRoom);
        }

        @Override
        @Transactional(readOnly = true)
        public Object getRooms(String email) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "User not found"));

                if (user.getEmployee() == null) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Logged in user is not linked to an employee");
                }

                return chatRoomRepository.findAllForEmployee(user.getEmployee().getId())
                                .stream()
                                .map(this::toRoomResponse)
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional
        public Object getOrCreateDirectRoom(UUID otherEmployeeId, String email) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "User not found"));

                if (user.getEmployee() == null) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Logged in user is not linked to an employee");
                }

                UUID currentEmployeeId = user.getEmployee().getId();

                if (currentEmployeeId.equals(otherEmployeeId)) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "You cannot create a direct room with yourself");
                }

                employeeRepository.findById(otherEmployeeId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Target employee not found"));

                return chatRoomRepository.findDirectRoomBetweenEmployees(
                                currentEmployeeId,
                                otherEmployeeId)
                                .map(this::toRoomResponse)
                                .orElseGet(() -> {
                                        CreateRoomRequest request = new CreateRoomRequest();
                                        request.setRoomName(buildDirectRoomName(currentEmployeeId, otherEmployeeId));
                                        request.setRoomType("DIRECT");
                                        request.setCreatedByEmployeeId(currentEmployeeId);
                                        request.setMemberEmployeeIds(List.of(otherEmployeeId));
                                        return (ChatRoomResponseDto) createRoom(request);
                                });
        }

        @Override
        public Object getMessages(UUID roomId) {

                return chatMessageRepository.findByRoomIdOrderByCreatedAtAsc(roomId);
        }


        @Override
        @Transactional
        public Object updateRoom(UUID roomId, CreateRoomRequest request) {

                ChatRoom room = chatRoomRepository.findById(roomId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Chat room not found"));

                if ("DIRECT".equalsIgnoreCase(room.getRoomType())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Direct chats cannot be edited");
                }

                Set<UUID> participantIds = new LinkedHashSet<>(
                                request.getMemberEmployeeIds() == null
                                                ? List.of()
                                                : request.getMemberEmployeeIds());

                participantIds.add(room.getCreatedByEmployeeId());

                if (participantIds.isEmpty()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "At least one room member is required");
                }

                for (UUID employeeId : participantIds) {
                        employeeRepository.findById(employeeId)
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND,
                                                        "Employee not found: " + employeeId));
                }

                room.setRoomName(request.getRoomName());
                room.setRoomType(request.getRoomType());
                room.setActive(true);

                participantRepository.deleteByRoomId(room.getId());
                room.getParticipants().clear();

                List<ChatParticipant> participants = participantIds.stream()
                                .map(employeeId -> ChatParticipant.builder()
                                                .room(room)
                                                .employeeId(employeeId)
                                                .admin(employeeId.equals(room.getCreatedByEmployeeId()))
                                                .joinedAt(LocalDateTime.now())
                                                .build())
                                .collect(Collectors.toList());

                room.getParticipants().addAll(participants);

                ChatRoom savedRoom = chatRoomRepository.save(room);
                messagingTemplate.convertAndSend("/topic/chat/rooms/update", toRoomResponse(savedRoom));

                return toRoomResponse(savedRoom);
        }

        @Override
        @Transactional
        public void deleteRoom(UUID roomId) {

                ChatRoom room = chatRoomRepository.findById(roomId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Chat room not found"));

                if ("DIRECT".equalsIgnoreCase(room.getRoomType())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Direct chats cannot be deleted");
                }

                room.setActive(false);
                chatRoomRepository.save(room);
                messagingTemplate.convertAndSend("/topic/chat/rooms/delete", roomId);
        }

        @Override
        @Transactional
        public Object sendMessage(
                        UUID roomId,
                        ChatMessageRequest request,
                        MultipartFile[] attachments) {

                ChatRoom room = chatRoomRepository.findById(roomId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Chat room not found"));

                if (request.getSenderEmployeeId() == null) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Sender employee id is required");
                }

                Employee sender = employeeRepository.findById(request.getSenderEmployeeId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Sender employee not found"));

                String messageText = request.getMessage() == null ? "" : request.getMessage().trim();
                boolean hasAttachments = hasUsableAttachments(attachments);

                if (messageText.isBlank() && !hasAttachments) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Message text or attachment is required");
                }

                String senderName = request.getSenderName();

                if (senderName == null || senderName.isBlank()) {
                        senderName = buildEmployeeName(sender);
                }

                ChatMessage message = ChatMessage.builder()
                                .room(room)
                                .senderEmployeeId(request.getSenderEmployeeId())
                                .senderName(senderName)
                                .message(messageText)
                                .createdAt(LocalDateTime.now())
                                .build();

                addAttachments(message, attachments);

                ChatMessage saved = chatMessageRepository.save(message);

                messagingTemplate.convertAndSend("/topic/chat/" + roomId, saved);
                notifyRoomMembers(room, sender, saved);

                return saved;
        }

        @Override
        public Object editMessage(
                        UUID messageId,
                        EditMessageRequest request) {

                ChatMessage message = chatMessageRepository.findById(messageId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Chat message not found"));

                message.setMessage(request.getMessage());
                message.setEdited(true);
                message.setEditedAt(LocalDateTime.now());

                return chatMessageRepository.save(message);
        }

        @Override
        @Transactional
        public Object deleteMessage(UUID messageId) {

                ChatMessage message = chatMessageRepository.findById(messageId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Chat message not found"));

                message.setDeleted(true);
                message.setMessage("This message was deleted");
                message.setEdited(false);
                message.setEditedAt(null);
                message.getAttachments().clear();

                ChatMessage saved = chatMessageRepository.save(message);

                messagingTemplate.convertAndSend("/topic/chat/" + saved.getRoom().getId(), saved);
                messagingTemplate.convertAndSend("/topic/chat/delete", messageId);

                return saved;
        }

        @Override
        @Transactional
        public Object reactToMessage(UUID messageId, ReactionRequestDto request, String email) {
                if (request == null || request.getEmoji() == null || request.getEmoji().isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Reaction is required");
                }

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "User not found"));

                if (user.getEmployee() == null) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Logged in user is not linked to an employee");
                }

                ChatMessage message = chatMessageRepository.findById(messageId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Chat message not found"));

                if (Boolean.TRUE.equals(message.getDeleted())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Deleted messages cannot be reacted to");
                }

                Employee employee = user.getEmployee();
                String emoji = request.getEmoji().trim();

                chatReactionRepository.findByMessageAndEmployee(message, employee)
                                .ifPresentOrElse(existingReaction -> {
                                        if (emoji.equals(existingReaction.getEmoji())) {
                                                chatReactionRepository.delete(existingReaction);
                                                message.getReactions().removeIf(reaction ->
                                                                reaction.getId().equals(existingReaction.getId()));
                                        } else {
                                                existingReaction.setEmoji(emoji);
                                                chatReactionRepository.save(existingReaction);
                                        }
                                }, () -> {
                                        ChatReaction reaction = ChatReaction.builder()
                                                        .message(message)
                                                        .employee(employee)
                                                        .emoji(emoji)
                                                        .build();

                                        message.getReactions().add(reaction);
                                });

                ChatMessage saved = chatMessageRepository.save(message);

                messagingTemplate.convertAndSend("/topic/chat/" + saved.getRoom().getId() + "/reaction", saved);

                return saved;
        }

        private boolean hasUsableAttachments(MultipartFile[] attachments) {

                if (attachments == null || attachments.length == 0) {
                        return false;
                }

                for (MultipartFile attachment : attachments) {
                        if (attachment != null && !attachment.isEmpty()) {
                                return true;
                        }
                }

                return false;
        }

        private void addAttachments(ChatMessage message, MultipartFile[] attachments) {

                if (!hasUsableAttachments(attachments)) {
                        return;
                }

                for (MultipartFile file : attachments) {
                        if (file == null || file.isEmpty()) {
                                continue;
                        }

                        String storedPath = fileStorageService.uploadFile(file, "chat");
                        String downloadUrl = buildChatDownloadUrl(storedPath);
                        String fileName = file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()
                                        ? "Attachment"
                                        : file.getOriginalFilename();
                        String fileType = file.getContentType() == null || file.getContentType().isBlank()
                                        ? "application/octet-stream"
                                        : file.getContentType();

                        ChatAttachment attachment = ChatAttachment.builder()
                                        .message(message)
                                        .fileName(fileName)
                                        .fileType(fileType)
                                        .downloadUrl(downloadUrl)
                                        .fileSize(file.getSize())
                                        .build();

                        message.getAttachments().add(attachment);
                }
        }

        private String buildDirectRoomName(UUID currentEmployeeId, UUID otherEmployeeId) {

                Employee currentEmployee = employeeRepository.findById(currentEmployeeId).orElse(null);
                Employee otherEmployee = employeeRepository.findById(otherEmployeeId).orElse(null);

                String currentName = buildEmployeeName(currentEmployee);
                String otherName = buildEmployeeName(otherEmployee);

                if (!currentName.isBlank() && !otherName.isBlank()) {
                        return currentName + " & " + otherName;
                }

                return "Direct chat";
        }

        private String buildChatDownloadUrl(String storedPath) {
                if (storedPath == null || storedPath.isBlank()) {
                        return null;
                }

                String normalizedPath = storedPath.startsWith("/") ? storedPath.substring(1) : storedPath;
                String fileName = normalizedPath.contains("/")
                                ? normalizedPath.substring(normalizedPath.lastIndexOf("/") + 1)
                                : normalizedPath;
                String normalizedBaseUrl = baseUrl.endsWith("/")
                                ? baseUrl.substring(0, baseUrl.length() - 1)
                                : baseUrl;

                return normalizedBaseUrl + "/api/chat/" + fileName;
        }

        private ChatRoomResponseDto toRoomResponse(ChatRoom room) {

                List<ChatParticipantResponseDto> participants = room.getParticipants()
                                .stream()
                                .map(this::toParticipantResponse)
                                .collect(Collectors.toList());

                return ChatRoomResponseDto.builder()
                                .id(room.getId())
                                .roomName(room.getRoomName())
                                .roomType(room.getRoomType())
                                .createdByEmployeeId(room.getCreatedByEmployeeId())
                                .createdAt(room.getCreatedAt())
                                .active(room.getActive())
                                .participants(participants)
                                .build();
        }

        private ChatParticipantResponseDto toParticipantResponse(ChatParticipant participant) {

                Employee employee = employeeRepository.findById(participant.getEmployeeId()).orElse(null);
                String employeeName = buildEmployeeName(employee);

                return ChatParticipantResponseDto.builder()
                                .id(participant.getId())
                                .employeeId(participant.getEmployeeId())
                                .employeeName(employeeName == null || employeeName.isBlank() ? null : employeeName)
                                .admin(participant.getAdmin())
                                .joinedAt(participant.getJoinedAt())
                                .build();
        }

        private String buildEmployeeName(Employee employee) {

                if (employee == null) {
                        return "";
                }

                return Stream.of(employee.getFirstName(), employee.getLastName())
                                .filter(value -> value != null && !value.isBlank())
                                .collect(Collectors.joining(" "));
        }

        private void notifyRoomMembers(ChatRoom room, Employee sender, ChatMessage message) {
                if (room == null || sender == null || message == null) {
                        return;
                }

                String roomName = room.getRoomName() == null || room.getRoomName().isBlank()
                                ? "Chat"
                                : room.getRoomName();
                String senderName = buildEmployeeName(sender);
                String preview = message.getMessage() == null || message.getMessage().isBlank()
                                ? "Sent an attachment"
                                : message.getMessage();
                String cleanPreview = preview.replaceAll("<[^>]*>", "").trim();
                if (cleanPreview.length() > 120) {
                        cleanPreview = cleanPreview.substring(0, 117) + "...";
                }

                for (ChatParticipant participant : room.getParticipants()) {
                        UUID receiverId = participant.getEmployeeId();
                        if (receiverId == null || receiverId.equals(sender.getId())) {
                                continue;
                        }

                        try {
                                notificationService.sendNotification(
                                                NotificationRequestDto.builder()
                                                                .type("CHAT")
                                                                .date(java.time.LocalDate.now())
                                                                .title("New message")
                                                                .message(senderName + " in " + roomName + ": " + cleanPreview)
                                                                .senderId(sender.getId())
                                                                .receiverId(receiverId)
                                                                .clickAction("/chat")
                                                                .build());
                        } catch (Exception ex) {
                                // Chat delivery should not fail just because a notification could not be written.
                        }
                }
        }
}
