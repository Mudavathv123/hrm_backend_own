package com.hrms.hrm.controller;

import com.hrms.hrm.model.ChatAttachment;
import com.hrms.hrm.repository.ChatAttachmentRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.InputStream;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatFileController {

    private final ChatAttachmentRepository chatAttachmentRepository;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;

    @GetMapping("/{fileName:.+\\.[A-Za-z0-9]+}")
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> downloadLegacyChatFile(
            @PathVariable String fileName,
            @RequestParam(defaultValue = "inline") String disposition,
            Authentication authentication) {
        ChatAttachment attachment = chatAttachmentRepository.findFirstByDownloadUrlContaining(fileName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Chat attachment not found"));

        if (!canAccessAttachment(attachment, authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this chat attachment");
        }

        InputStream inputStream = fileStorageService.downloadFile(resolveStorageKey(attachment.getDownloadUrl()));
        InputStreamResource resource = new InputStreamResource(inputStream);

        return ResponseEntity.ok()
                .contentType(resolveMediaType(attachment.getFileType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        resolveDisposition(disposition) + "; filename=\"" + sanitizeFileName(attachment.getFileName()) + "\"")
                .body(resource);
    }

    private String resolveStorageKey(String storedValue) {
        if (storedValue == null || storedValue.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Chat attachment file is missing");
        }

        if (!storedValue.startsWith("http://") && !storedValue.startsWith("https://")) {
            return storedValue.startsWith("/") ? storedValue.substring(1) : storedValue;
        }

        try {
            String path = URI.create(storedValue).getPath();
            String key = path != null && path.startsWith("/") ? path.substring(1) : path;

            if (key != null && key.startsWith("api/chat/")) {
                return "chat/" + key.substring("api/chat/".length());
            }

            return key;
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid chat attachment file path");
        }
    }

    private MediaType resolveMediaType(String fileType) {
        if (fileType == null || fileType.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }

        try {
            return MediaType.parseMediaType(fileType);
        } catch (IllegalArgumentException ex) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "attachment";
        }

        return fileName.replace("\\", "_").replace("\"", "_").replace("/", "_");
    }

    private String resolveDisposition(String disposition) {
        return "attachment".equalsIgnoreCase(disposition) ? "attachment" : "inline";
    }

    private boolean canAccessAttachment(ChatAttachment attachment, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return false;
        }

        return userRepository.findByEmail(authentication.getName())
                .filter(user -> user.getEmployee() != null)
                .map(user -> {
                    UUID employeeId = user.getEmployee().getId();

                    return attachment.getMessage() != null
                            && attachment.getMessage().getRoom() != null
                            && Boolean.TRUE.equals(attachment.getMessage().getRoom().getActive())
                            && attachment.getMessage().getRoom().getParticipants().stream()
                                    .anyMatch(participant -> employeeId.equals(participant.getEmployeeId()));
                })
                .orElse(false);
    }
}
