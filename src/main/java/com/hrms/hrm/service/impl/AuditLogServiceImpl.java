package com.hrms.hrm.service.impl;

import com.hrms.hrm.model.AuditLog;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.AuditLogRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Override
    public void log(String action, String module, String details) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = (auth != null) ? auth.getName() : "SYSTEM";
            
            User user = userRepository.findByEmail(username).orElse(null);
            
            HttpServletRequest request = null;
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                request = attributes.getRequest();
            }

            AuditLog logEntry = AuditLog.builder()
                    .action(action)
                    .module(module)
                    .details(details)
                    .performerId(user != null ? user.getId() : null)
                    .performerName(user != null ? user.getUsername() : username)
                    .timestamp(LocalDateTime.now())
                    .ipAddress(request != null ? request.getRemoteAddr() : "127.0.0.1")
                    .build();

            auditLogRepository.save(logEntry);
            log.info("Audit Log saved: {} - {} by {}", module, action, username);
        } catch (Exception e) {
            log.error("Failed to save audit log", e);
        }
    }

    @Override
    public org.springframework.data.domain.Page<AuditLog> getAllLogs(int page, int size, String module) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(page, size);
        if (module != null && !module.isEmpty()) {
            return auditLogRepository.findByModuleOrderByTimestampDesc(module, pageRequest);
        } else {
            return auditLogRepository.findAllByOrderByTimestampDesc(pageRequest);
        }
    }

    @Override
    public java.util.List<AuditLog> getAllLogsList(String module) {
        if (module != null && !module.isEmpty()) {
            return auditLogRepository.findByModuleOrderByTimestampDesc(module);
        } else {
            return auditLogRepository.findAllByOrderByTimestampDesc();
        }
    }

    @Override
    public void deleteAuditLog(UUID id) {
        auditLogRepository.deleteById(id);
    }
}
