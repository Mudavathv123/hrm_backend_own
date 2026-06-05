package com.hrms.hrm.payroll.controller;

<<<<<<< HEAD
import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.payroll.config.ExperienceLetterPdfGenerator;
import com.hrms.hrm.payroll.config.RelievingLetterPdfGenerator;
import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
import com.hrms.hrm.payroll.service.impl.DocumentService;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
=======
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.ByteArrayResource;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
<<<<<<< HEAD
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
=======
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.payroll.model.Document;
import com.hrms.hrm.payroll.repository.DocumentRepository;
import com.hrms.hrm.payroll.service.impl.DocumentService;

import lombok.RequiredArgsConstructor;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentRepository documentRepository;
<<<<<<< HEAD
    private final FileStorageService fileStorageService;
    private final ExperienceLetterPdfGenerator experienceLetterPdfGenerator;
    private final RelievingLetterPdfGenerator relievingLetterPdfGenerator;
    private final EmployeeRepository employeeRepository;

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

        documentRepository.normalizeNullDownloadCounts();
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        String s3Key = doc.getS3Url();

        if (s3Key == null || s3Key.isBlank()) {
            throw new ResourceNotFoundException("Document file is missing");
        }

        InputStream inputStream = fileStorageService.downloadFile(s3Key);

        InputStreamResource resource = new InputStreamResource(inputStream);
        doc.setDownloadCount(doc.getDownloadCount() == null ? 1 : doc.getDownloadCount() + 1);
        documentRepository.save(doc);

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
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        String s3Url = experienceLetterPdfGenerator.generateExperienceLetter(employeeId);
        
        Document doc = Document.builder()
                .employeeId(employeeId)
                .documentType("EXPERIENCE_LETTER")
                .documnetType("EXPERIENCE_LETTER")
                .fileName("Experience_Letter_" + employee.getEmployeeId() + ".pdf")
                .contentType("application/pdf")
                .s3Url(s3Url)
                .uploadedAt(java.time.LocalDateTime.now())
                .downloadCount(0)
                .build();
        
        return ResponseEntity.ok(documentRepository.save(doc));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    @GetMapping("/relieving/{employeeId}")
    public ResponseEntity<Document> generateRelieving(@PathVariable UUID employeeId, Authentication authentication) throws Exception {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        String s3Url = relievingLetterPdfGenerator.generateRelievingLetter(employeeId);
        
        Document doc = Document.builder()
                .employeeId(employeeId)
                .documentType("RELIEVING_LETTER")
                .documnetType("RELIEVING_LETTER")
                .fileName("Relieving_Letter_" + employee.getEmployeeId() + ".pdf")
                .contentType("application/pdf")
                .s3Url(s3Url)
                .uploadedAt(java.time.LocalDateTime.now())
                .downloadCount(0)
                .build();
        
        return ResponseEntity.ok(documentRepository.save(doc));
    }

    @DeleteMapping("/employee/{employeeId}/letters")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteEmployeeLetters(@PathVariable UUID employeeId) {

        documentRepository.normalizeNullDownloadCounts();
        List<Document> docs = documentRepository.findByEmployeeId(employeeId);

        if (docs.isEmpty()) {
            throw new ResourceNotFoundException("No documents found for employee");
        }

        int deletedCount = 0;

        for (Document doc : docs) {

            if ("EXPERIENCE".equals(doc.getDocumentType()) ||
                    "RELIEVING".equals(doc.getDocumentType()) ||
                    "EXPERIENCE_LETTER".equals(doc.getDocumentType()) ||
                    "RELIEVING_LETTER".equals(doc.getDocumentType())) {

                if (doc.getS3Url() != null && !doc.getS3Url().isBlank()) {
                    fileStorageService.deleteFile(doc.getS3Url());
                }

                documentRepository.delete(doc);
                deletedCount++;
            }
        }

        return ResponseEntity.ok(
                ApiResponse.success(
                        null,
                        "Deleted " + deletedCount + " letter(s) successfully"
                )
        );
    }


    @GetMapping("/verify/{employeeId}")
    public ResponseEntity<String> verifyEmployee(@PathVariable UUID employeeId) throws IOException {

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        String issuedDate = java.time.LocalDate.now().format(formatter);
        String joiningDate = emp.getJoiningDate() != null
                ? emp.getJoiningDate().format(formatter) : "N/A";
        String resignedDate = emp.getResignationDate() != null
                ? emp.getResignationDate().format(formatter) : "N/A";

        String employeeName = emp.getFirstName() + " " + emp.getLastName();
        String employeeCode = emp.getEmployeeId();


        InputStream is = getClass().getClassLoader()
                .getResourceAsStream("static/logo/company-logo.png");

        String logo = "";
        if (is != null) {
            byte[] bytes = is.readAllBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            logo = "data:image/png;base64," + base64;
        }

        String html = """
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Document Verification</title>

<style>
    body {
        margin: 0;
        font-family: 'Segoe UI', sans-serif;
        background: #f4f6f9;
    }

    .container {
        max-width: 500px;
        margin: 40px auto;
        background: #fff;
        border-radius: 12px;
        box-shadow: 0 4px 20px rgba(0,0,0,0.1);
        overflow: hidden;
        text-align: center;
    }

    .header {
        background: #0d6efd;
        color: white;
        padding: 20px;
    }

    .logo {
        width: 120px;
        margin-bottom: 10px;
    }

    .badge {
        font-size: 50px;
        color: #28a745;
        margin: 15px 0;
    }

    .content {
        padding: 20px;
    }

    .row {
        display: flex;
        justify-content: space-between;
        padding: 8px 0;
        border-bottom: 1px solid #eee;
        font-size: 14px;
    }

    .label {
        font-weight: bold;
        color: #555;
    }

    .value {
        color: #222;
    }

    .status {
        margin-top: 15px;
        padding: 10px;
        background: #e6f4ea;
        color: #28a745;
        border-radius: 6px;
        font-weight: bold;
    }

    .footer {
        font-size: 12px;
        color: #777;
        padding: 15px;
        background: #fafafa;
    }

    @media(max-width: 600px) {
        .container {
            margin: 10px;
        }
    }
</style>
</head>

<body>

<div class="container">
  
    <div class="header">
        <!-- Replace with your real logo URL -->
       <img src="%s" class="logo"/>
        <h3>Raynx Systems Pvt Ltd</h3>
    </div>

    <div class="badge">✔</div>

    <div class="content">
        <h2 style="color:#28a745;">Document Verified</h2>

        <div class="row">
            <div class="label">Employee ID</div>
            <div class="value">%s</div>
        </div>

        <div class="row">
            <div class="label">Employee Name</div>
            <div class="value">%s</div>
        </div>

        <div class="row">
            <div class="label">Issued Date</div>
            <div class="value">%s</div>
        </div>

        <div class="row">
            <div class="label">Joining Date</div>
            <div class="value">%s</div>
        </div>

        <div class="row">
            <div class="label">Resigned Date</div>
            <div class="value">%s</div>
        </div>

        <div class="status">
            ✔ Digitally Signed & Verified
        </div>
    </div>

    <div class="footer">
        This document is electronically generated and verified by Raynx HRMS.
        <br/>Scan QR again to re-validate.
    </div>

</div>

</body>
</html>
""".formatted(
                logo,
                employeeCode,
                employeeName,
                issuedDate,
                joiningDate,
                resignedDate
        );

        return ResponseEntity.ok()
                .header("Content-Type", "text/html")
                .body(html);
    }


=======

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Document>> upload(

            @RequestParam MultipartFile file,
            @RequestParam String documentType,
            @RequestParam UUID employeeId,
            @RequestParam UUID uploadedBy) {
        return ResponseEntity.ok(ApiResponse.success(documentService.upload(file, documentType, employeeId, uploadedBy),
                "Document uploaded successfully"));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR', 'MANAGER', 'EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<Document>>> getEmployeeDocs(@PathVariable UUID employeeId) {
        return ResponseEntity
                .ok(ApiResponse.success(documentService.getDocuments(employeeId), "Document fetched successfully"));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER','EMPLOYEE')")
    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID documentId) throws Exception {

        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        Path path = Path.of(doc.getLocalPath());
        ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + doc.getFileName())
                .contentType(MediaType.parseMediaType(doc.getContentType()))
                .body(resource);

    }

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
