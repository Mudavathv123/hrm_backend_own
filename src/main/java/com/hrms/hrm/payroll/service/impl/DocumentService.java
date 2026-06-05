package com.hrms.hrm.payroll.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

<<<<<<< HEAD
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.UserRepository;
import jakarta.annotation.PostConstruct;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
<<<<<<< HEAD
import com.hrms.hrm.repository.EmployeeRepository;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.service.FileStorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
<<<<<<< HEAD
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    @PostConstruct
    public void normalizeExistingDocuments() {
        documentRepository.normalizeNullDownloadCounts();
    }
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    public Document upload(
            MultipartFile file,
            String documentType,
            UUID employeeId,
<<<<<<< HEAD
            String uploaderEmail) {

        String s3Key = fileStorageService.uploadFile(file, "documents");
        String cloudFrontUrl = fileStorageService.generatePresinedUrl(s3Key);

        User user = userRepository.findByEmail(uploaderEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UUID uploaderId = user.getEmployee() != null ? user.getEmployee().getId() : null;
=======
            UUID uploadedBy)  {
                
        // Upload using common service
        String filePathOrKey = fileStorageService.uploadFile(file);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        Document document = Document.builder()
                .employeeId(employeeId)
                .contentType(file.getContentType())
                .documnetType(documentType)
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
<<<<<<< HEAD
                .localPath(null)
                .s3Url(cloudFrontUrl)
                .uploadedBy(uploaderId)
                .uploadedAt(LocalDateTime.now())
                .downloadCount(0)
=======
                .localPath(filePathOrKey) // works for both local & S3 key
                .s3Url(null) // optional if you later support presigned URLs
                .uploadedBy(uploadedBy)
                .uploadedAt(LocalDateTime.now())
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                .build();

        return documentRepository.save(document);
    }

    public List<Document> getDocuments(UUID employeeId) {
<<<<<<< HEAD
        documentRepository.normalizeNullDownloadCounts();
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        return documentRepository.findByEmployeeId(employeeId);
    }

    public void deleteDocument(UUID documentId) {
<<<<<<< HEAD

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
=======
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        fileStorageService.deleteFile(document.getLocalPath());

        documentRepository.delete(document);
    }
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
