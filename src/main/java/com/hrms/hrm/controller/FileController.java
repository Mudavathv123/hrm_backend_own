package com.hrms.hrm.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
<<<<<<< HEAD
import java.io.InputStream;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
=======

import org.springframework.beans.factory.annotation.Value;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

<<<<<<< HEAD
import com.hrms.hrm.model.FileAttachment;
import com.hrms.hrm.repository.FileAttachmentRepository;
import com.hrms.hrm.service.FileStorageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
=======
@RestController
@RequestMapping("/api/files")
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
public class FileController {

    @Value("${file.upload.dir}")
    private String uploadDir;

<<<<<<< HEAD
    private final FileAttachmentRepository fileAttachmentRepository;
    private final FileStorageService fileStorageService;

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> downloadById(@PathVariable("fileId") UUID fileId) throws IOException {
        FileAttachment attachment = fileAttachmentRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));

        InputStream inputStream = fileStorageService.downloadFile(attachment.getFileUrl());
        InputStreamResource resource = new InputStreamResource(inputStream);

        String contentType = attachment.getFileType();
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + attachment.getFileName() + "\"")
                .body(resource);
    }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @GetMapping("/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable("fileName") String fileName
) throws IOException {

        Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            throw new RuntimeException("File not found");
        }

        String contentType = Files.probeContentType(filePath);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))  
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
