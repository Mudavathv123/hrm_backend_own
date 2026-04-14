package com.hrms.hrm.service;

import com.hrms.hrm.model.AuditLog;
public interface AuditLogService {
    void log(String action, String module, String details);
    org.springframework.data.domain.Page<AuditLog> getAllLogs(int page, int size, String module);
    java.util.List<AuditLog> getAllLogsList(String module);
}
