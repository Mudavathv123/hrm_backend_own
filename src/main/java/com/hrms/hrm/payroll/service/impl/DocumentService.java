package com.hrms.hrm.payroll.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.service.FileStorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    @PostConstruct
    public void normalizeExistingDocuments() {
        documentRepository.normalizeNullDownloadCounts();
    }

    public Document upload(
            MultipartFile file,
            String documentType,
            UUID employeeId,
            String uploaderEmail) {

        String s3Key = fileStorageService.uploadFile(file, "documents");
        String cloudFrontUrl = fileStorageService.generatePresinedUrl(s3Key);

        User user = userRepository.findByEmail(uploaderEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UUID uploaderId = user.getEmployee() != null ? user.getEmployee().getId() : null;

        Document document = Document.builder()
                .employeeId(employeeId)
                .contentType(file.getContentType())
                .documnetType(documentType)
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .localPath(null)
                .s3Url(cloudFrontUrl)
                .uploadedBy(uploaderId)
                .uploadedAt(LocalDateTime.now())
                .downloadCount(0)
                .build();

        return documentRepository.save(document);
    }

    public List<Document> getDocuments(UUID employeeId) {
        documentRepository.normalizeNullDownloadCounts();
        return documentRepository.findByEmployeeId(employeeId);
    }

    public void deleteDocument(UUID documentId) {

        documentRepository.normalizeNullDownloadCounts();
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        String s3Key = document.getS3Url();

        if (s3Key != null && !s3Key.isBlank()) {
            fileStorageService.deleteFile(s3Key);
        }

        documentRepository.delete(document);
    }

    public String getFileUrl(Document document) {
        return fileStorageService.generatePresinedUrl(document.getS3Url());
    }
}
