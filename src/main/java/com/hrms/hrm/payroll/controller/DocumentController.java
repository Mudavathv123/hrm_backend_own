package com.hrms.hrm.payroll.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.payroll.config.ExperienceLetterPdfGenerator;
import com.hrms.hrm.payroll.config.RelievingLetterPdfGenerator;
import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
import com.hrms.hrm.payroll.service.impl.DocumentService;
import com.hrms.hrm.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final ExperienceLetterPdfGenerator experienceLetterPdfGenerator;
    private final RelievingLetterPdfGenerator relievingLetterPdfGenerator;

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

    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<Document>>> getEmployeeDocs(@PathVariable UUID employeeId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        documentService.getDocuments(employeeId),
                        "Document fetched successfully"
                )
        );
    }

    @GetMapping("/{documentId}/download")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    public ResponseEntity<Resource> download(@PathVariable UUID documentId) {

        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        String s3Key = doc.getS3Url();

        if (s3Key == null || s3Key.isBlank()) {
            throw new ResourceNotFoundException("Document file is missing");
        }

        InputStream inputStream = fileStorageService.downloadFile(s3Key);

        InputStreamResource resource = new InputStreamResource(inputStream);

        MediaType mediaType;

        try {
            String type = Files.probeContentType(Paths.get(doc.getFileName()));
            mediaType = type != null ? MediaType.parseMediaType(type) : MediaType.APPLICATION_OCTET_STREAM;
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getFileName() + "\"")
                .contentType(mediaType)
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable UUID documentId) {

        documentService.deleteDocument(documentId);

        return ResponseEntity.ok(
                ApiResponse.success(null, "Document deleted successfully")
        );
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    @GetMapping("/experience/{employeeId}")
    public ResponseEntity<Document> generateExperience(@PathVariable UUID employeeId, Authentication authentication) throws Exception {
        String s3Url = experienceLetterPdfGenerator.generateExperienceLetter(employeeId);
        
        Document doc = Document.builder()
                .employeeId(employeeId)
                .documentType("EXPERIENCE_LETTER")
                .documnetType("EXPERIENCE_LETTER")
                .fileName("Experience_Letter_" + employeeId + ".pdf")
                .contentType("application/pdf")
                .s3Url(s3Url)
                .uploadedAt(java.time.LocalDateTime.now())
                .build();
        
        return ResponseEntity.ok(documentRepository.save(doc));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    @GetMapping("/relieving/{employeeId}")
    public ResponseEntity<Document> generateRelieving(@PathVariable UUID employeeId, Authentication authentication) throws Exception {
        String s3Url = relievingLetterPdfGenerator.generateRelievingLetter(employeeId);
        
        Document doc = Document.builder()
                .employeeId(employeeId)
                .documentType("RELIEVING_LETTER")
                .documnetType("RELIEVING_LETTER")
                .fileName("Relieving_Letter_" + employeeId + ".pdf")
                .contentType("application/pdf")
                .s3Url(s3Url)
                .uploadedAt(java.time.LocalDateTime.now())
                .build();
        
        return ResponseEntity.ok(documentRepository.save(doc));
    }
}