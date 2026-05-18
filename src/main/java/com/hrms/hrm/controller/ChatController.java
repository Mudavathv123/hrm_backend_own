package com.hrms.hrm.controller;

import com.hrms.hrm.dto.ChatMessageRequest;
import com.hrms.hrm.dto.CreateRoomRequest;
import com.hrms.hrm.dto.EditMessageRequest;
import com.hrms.hrm.dto.ReactionRequestDto;
import jakarta.validation.Valid;
import com.hrms.hrm.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/room")
    public ResponseEntity<?> createRoom(
            @Valid @RequestBody CreateRoomRequest request
    ) {

        return ResponseEntity.ok(
                chatService.createRoom(request)
        );
    }

    @GetMapping("/rooms")
    public ResponseEntity<?> getRooms(Authentication authentication) {

        return ResponseEntity.ok(
                chatService.getRooms(authentication.getName())
        );
    }


    @PutMapping("/room/{roomId}")
    public ResponseEntity<?> updateRoom(
            @PathVariable UUID roomId,
            @Valid @RequestBody CreateRoomRequest request
    ) {

        return ResponseEntity.ok(
                chatService.updateRoom(roomId, request)
        );
    }

    @DeleteMapping("/room/{roomId}")
    public ResponseEntity<?> deleteRoom(
            @PathVariable UUID roomId
    ) {

        chatService.deleteRoom(roomId);

        return ResponseEntity.ok().build();
    }
    @PostMapping("/direct/{employeeId}")
    public ResponseEntity<?> getOrCreateDirectRoom(
            @PathVariable UUID employeeId,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                chatService.getOrCreateDirectRoom(
                        employeeId,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<?> getMessages(
            @PathVariable UUID roomId
    ) {

        return ResponseEntity.ok(
                chatService.getMessages(roomId)
        );
    }

    @PostMapping("/{roomId}/message")
    public ResponseEntity<?> sendMessage(
            @PathVariable UUID roomId,
            @RequestPart("data") ChatMessageRequest request,
            @RequestPart(value = "attachments", required = false)
            MultipartFile[] attachments
    ) {

        return ResponseEntity.ok(
                chatService.sendMessage(
                        roomId,
                        request,
                        attachments
                )
        );
    }

    @PutMapping("/message/{messageId}")
    public ResponseEntity<?> editMessage(
            @PathVariable UUID messageId,
            @RequestBody EditMessageRequest request
    ) {

        return ResponseEntity.ok(
                chatService.editMessage(messageId, request)
        );
    }

    @DeleteMapping("/message/{messageId}")
    public ResponseEntity<?> deleteMessage(
            @PathVariable UUID messageId
    ) {

        return ResponseEntity.ok(
                chatService.deleteMessage(messageId)
        );
    }

    @PostMapping("/message/{messageId}/reactions")
    public ResponseEntity<?> reactToMessage(
            @PathVariable UUID messageId,
            @RequestBody ReactionRequestDto request,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                chatService.reactToMessage(messageId, request, authentication.getName())
        );
    }
}
