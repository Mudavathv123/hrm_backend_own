package com.hrms.hrm.controller;

import com.hrms.hrm.model.AuditLog;
import com.hrms.hrm.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'HR')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(required = false) String module) {

        Page<AuditLog> logPage = auditLogService.getAllLogs(page, size, module);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", logPage.getContent());
        response.put("totalElements", logPage.getTotalElements());
        response.put("totalPages", logPage.getTotalPages());
        response.put("currentPage", logPage.getNumber());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportLogs(@RequestParam(required = false) String module) {
        List<AuditLog> logs = auditLogService.getAllLogsList(module);
        
        StringBuilder csv = new StringBuilder();
        csv.append("Timestamp,Module,Action,Performer,Employee Code,IP Address,Device,Location,Details\n");
        
        for (AuditLog log : logs) {
            csv.append(String.format("%s,%s,%s,%s,%s,%s,\"%s\",\"%s\",\"%s\"\n",
                log.getTimestamp(),
                log.getModule(),
                log.getAction(),
                log.getPerformerName() != null ? log.getPerformerName() : "SYSTEM",
                log.getPerformerEmployeeCode() != null ? log.getPerformerEmployeeCode() : "",
                log.getIpAddress(),
                log.getDevice() != null ? log.getDevice().replace("\"", "\"\"") : "",
                log.getLocation() != null ? log.getLocation().replace("\"", "\"\"") : "",
                log.getDetails() != null ? log.getDetails().replace("\"", "\"\"") : ""));
        }
        
        byte[] data = csv.toString().getBytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=audit_logs.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteLog(@PathVariable UUID id) {
        auditLogService.deleteAuditLog(id);
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Audit log deleted successfully");
        return ResponseEntity.ok(response);
    }
}
