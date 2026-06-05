package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.EodRequestDto;
import com.hrms.hrm.dto.EodResponseDto;
import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.EodReport;
import com.hrms.hrm.model.FileAttachment;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.EodReportRepository;
import com.hrms.hrm.repository.FileAttachmentRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.EodReportService;
import com.hrms.hrm.service.FileStorageService;
import com.hrms.hrm.service.NotificationService;
import com.hrms.hrm.util.DtoMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

<<<<<<< HEAD
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
=======
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EodReportServiceImpl implements EodReportService {

    private final EodReportRepository eodReportRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final FileStorageService fileStorageService;
    private final FileAttachmentRepository fileAttachmentRepository;

    @Override
    @Transactional
    public EodResponseDto createEod(
            EodRequestDto request,
            List<MultipartFile> attachments) {

        Employee emp = employeeRepository.findById(UUID.fromString(request.getEmployeeId()))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        String employeeFullName = emp.getFirstName() + " " + emp.getLastName();

        EodReport report = EodReport.builder()
                .employeeName(employeeFullName)
                .employeeCode(request.getEmployeeCode())
                .employeeId(request.getEmployeeId())
                .date(request.getDate())
                .workSummary(request.getWorkSummary())
                .blockers(request.getBlockers())
                .status(EodReport.Status.valueOf(request.getStatus().toUpperCase()))
                .build();

        EodReport savedReport = eodReportRepository.save(report);

        if (attachments != null && !attachments.isEmpty()) {

            for (MultipartFile file : attachments) {
<<<<<<< HEAD

                String contentType = file.getContentType();

                if (!List.of(
                        "application/pdf",
                        "image/png",
                        "image/jpeg",
                        "application/zip",
                        "application/x-zip-compressed",
                        "text/plain",
                        "text/csv",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet").contains(contentType)) {

                    throw new RuntimeException("Unsupported file type: " + contentType);
                }

                try {
                    String fileUrl = fileStorageService.uploadFile(file, "eod");
=======
                try {
                    String fileUrl = fileStorageService.uploadFile(file);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                    FileAttachment attachment = FileAttachment.builder()
                            .fileName(file.getOriginalFilename())
                            .fileType(file.getContentType())
                            .fileSize(file.getSize())
                            .fileUrl(fileUrl)
                            .uploadedAt(Instant.now())
                            .module("EOD")
                            .eodReport(savedReport)
                            .build();

                    savedReport.getAttachments().add(attachment);

                } catch (Exception e) {
                    log.error("Failed to upload EOD file {}: {}",
                            file.getOriginalFilename(), e.getMessage());
                }
            }
        }

        sendAdminNotification(emp, request.getDate(), "New EOD Report Submitted");

        log.info("EOD report created - Employee: {}, Date: {}",
                employeeFullName, request.getDate());

        return DtoMapper.toDto(savedReport, fileStorageService);
    }

    @Override
    @Transactional
    public EodResponseDto updateEod(
            UUID id,
            EodRequestDto request,
            List<MultipartFile> attachments) {

        EodReport report = eodReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "EOD not found with id: " + id));

        if (request.getEmployeeCode() != null)
            report.setEmployeeCode(request.getEmployeeCode());

        if (request.getDate() != null)
            report.setDate(request.getDate());

        if (request.getWorkSummary() != null)
            report.setWorkSummary(request.getWorkSummary());

        if (request.getBlockers() != null)
            report.setBlockers(request.getBlockers());

        if (request.getStatus() != null)
            report.setStatus(EodReport.Status.valueOf(request.getStatus().toUpperCase()));

        if (attachments != null && !attachments.isEmpty()) {

            for (MultipartFile file : attachments) {
<<<<<<< HEAD

                String contentType = file.getContentType();

                if (!List.of(
                        "application/pdf",
                        "image/png",
                        "image/jpeg",
                        "application/zip",
                        "application/x-zip-compressed",
                        "text/plain",
                        "text/csv",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet").contains(contentType)) {

                    throw new RuntimeException("Unsupported file type: " + contentType);
                }

                try {
                    String fileUrl = fileStorageService.uploadFile(file, "eod");
=======
                try {
                    String fileUrl = fileStorageService.uploadFile(file);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                    FileAttachment attachment = FileAttachment.builder()
                            .fileName(file.getOriginalFilename())
                            .fileType(file.getContentType())
                            .fileSize(file.getSize())
                            .fileUrl(fileUrl)
                            .uploadedAt(Instant.now())
                            .module("EOD")
                            .eodReport(report)
                            .build();

                    report.getAttachments().add(attachment);

                } catch (Exception e) {
                    log.error("Failed to upload EOD file {}: {}",
                            file.getOriginalFilename(), e.getMessage());
                }
            }
        }

        EodReport updated = eodReportRepository.save(report);

        Employee emp = employeeRepository
                .findById(UUID.fromString(report.getEmployeeId()))
                .orElseThrow();

<<<<<<< HEAD
        sendAdminNotification(emp, report.getDate(), "EOD Report Updated" );
=======
        sendAdminNotification(emp, report.getDate(), "EOD Report Updated");
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        return DtoMapper.toDto(updated, fileStorageService);
    }

    @Override
    @Transactional
    public EodResponseDto updateStatus(UUID id, String status) {

        EodReport report = eodReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EOD not found with id: " + id));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        EodReport.Status newStatus;
        try {
            newStatus = EodReport.Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid status value: " + status);
        }

        // Prevent re-approving / re-rejecting
        if (report.getStatus() == newStatus) {
            return DtoMapper.toDto(report, fileStorageService);
        }

        report.setStatus(newStatus);

        EodReport updated = eodReportRepository.save(report);

        // Send notification to employee
        Employee emp = employeeRepository
                .findById(UUID.fromString(report.getEmployeeId()))
                .orElseThrow();

        sendStatusNotification(emp, report.getDate(), newStatus);

        log.info("EOD status updated - ID: {}, Status: {}", id, newStatus);

        return DtoMapper.toDto(updated, fileStorageService);
    }

    @Override
    public List<EodResponseDto> getEmployeeEods(String employeeId) {
        return eodReportRepository
                .findByEmployeeId(employeeId,
                        Sort.by(Sort.Direction.DESC, "date"))
                .stream()
                .map(eod -> DtoMapper.toDto(eod, fileStorageService))
                .toList();
    }

    @Override
    public List<EodResponseDto> getAllEods() {
        return eodReportRepository
                .findAll(Sort.by(Sort.Direction.DESC, "date"))
                .stream()
                .map(eod -> DtoMapper.toDto(eod, fileStorageService))
                .toList();
    }

    @Override
    public void deleteEod(UUID id) {
        eodReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EOD not found with id: " + id));

        eodReportRepository.deleteById(id);
        log.info("EOD report deleted - ID: {}", id);
    }

    private void sendAdminNotification(Employee emp, LocalDate date, String title) {
        List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);

        admins.forEach(admin -> {
            if (admin.getEmployee() == null)
                return;

            notificationService.sendNotification(
                    NotificationRequestDto.builder()
                            .type("EOD")
                            .title(title)
                            .date(LocalDate.now())
                            .message("EOD submitted by " +
                                    emp.getFirstName() + " " + emp.getLastName() +
                                    " for " + date)
                            .senderId(emp.getId())
                            .receiverId(admin.getEmployee().getId())
                            .targetRole("ROLE_ADMIN")
<<<<<<< HEAD
                            .clickAction("/eod-report")
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                            .build());
        });
    }

    private void sendStatusNotification(Employee emp,
            LocalDate date,
            EodReport.Status status) {

        User employeeUser = userRepository.findByEmail(emp.getEmail())
                .orElse(null);

        if (employeeUser == null)
            return;

        notificationService.sendNotification(
                NotificationRequestDto.builder()
                        .type("EOD")
                        .title("EOD " + status.name())
                        .date(LocalDate.now())
                        .message("Your EOD for " + date + " has been " + status.name())
                        .senderId(null)
                        .receiverId(emp.getId())
                        .targetRole(employeeUser.getRole().name())
<<<<<<< HEAD
                        .clickAction("/eod-report")
                        .build());
    }


    @Override
    public ResponseEntity<Resource> downloadAttachment(UUID attachmentId) {

        FileAttachment attachment = fileAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        InputStream inputStream = fileStorageService.downloadFile(attachment.getFileUrl());

        InputStreamResource resource = new InputStreamResource(inputStream);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + attachment.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

=======
                        .build());
    }

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
