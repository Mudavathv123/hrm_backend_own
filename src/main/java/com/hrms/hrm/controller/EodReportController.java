package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.dto.EodRequestDto;
import com.hrms.hrm.dto.EodResponseDto;
import com.hrms.hrm.dto.StatusUpdateRequest;
import com.hrms.hrm.service.EodReportService;
import lombok.RequiredArgsConstructor;

<<<<<<< HEAD
import org.springframework.core.io.Resource;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/eod")
@RequiredArgsConstructor
public class EodReportController {

    private final EodReportService eodReportService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<EodResponseDto>> createEod(

            @RequestPart("eod") EodRequestDto request,

            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        eodReportService.createEod(request, attachments),
                        "EOD created successfully"));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<EodResponseDto>> updateEod(

            @PathVariable UUID id,

            @RequestPart("eod") EodRequestDto request,

            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        eodReportService.updateEod(id, request, attachments),
                        "EOD updated successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EodResponseDto>> updateStatus(
            @PathVariable("id") UUID id,
            @RequestBody StatusUpdateRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        eodReportService.updateStatus(id, request.getStatus()),
                        "EOD status updated successfully"));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<EodResponseDto>>> getByEmployee(@PathVariable String employeeId) {
        return ResponseEntity.ok(
                ApiResponse.success(eodReportService.getEmployeeEods(employeeId), "Employee EODs Fetched"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EodResponseDto>>> getAll() {
        return ResponseEntity.ok(
                ApiResponse.success(eodReportService.getAllEods(), "All EODs fetched"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        eodReportService.deleteEod(id);
        return ResponseEntity.ok(ApiResponse.success(null, "EOD Deleted"));
    }
<<<<<<< HEAD

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable UUID attachmentId) {

        return eodReportService.downloadAttachment(attachmentId);
    }
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
