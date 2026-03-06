package com.hrms.hrm.payroll.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
import com.hrms.hrm.payroll.service.impl.DocumentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentRepository documentRepository;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<Document>> upload(
            @RequestParam MultipartFile file,
            @RequestParam String documentType,
            @RequestParam UUID employeeId,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                ApiResponse.success(
                        documentService.upload(file, documentType, employeeId, email),
                        "Document uploaded successfully"
                )
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR', 'MANAGER', 'EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<Document>>> getEmployeeDocs(@PathVariable UUID employeeId) {
        return ResponseEntity
                .ok(ApiResponse.success(documentService.getDocuments(employeeId), "Document fetched successfully"));
    }

    @GetMapping("/{documentId}/download")
    // endpoint only returns a CloudFront URL, authentication is optional
    // authorization has already been handled by SecurityConfig (permitAll)
    public ResponseEntity<ApiResponse<String>> download(@PathVariable UUID documentId) {

        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        String s3Key = doc.getS3Url();
        if (s3Key == null || s3Key.isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND,
                "Document file is not yet stored"
            );
        }

        String cloudFrontUrl = documentService.getFileUrl(doc);

        return ResponseEntity.ok(
                ApiResponse.success(cloudFrontUrl, "File URL generated")
        );
    }


    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable UUID documentId) {

        documentService.deleteDocument(documentId);

        return ResponseEntity.ok(
                ApiResponse.success(null, "Document deleted successfully")
        );
    }

}
