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
                    .performerEmployeeCode(user != null && user.getEmployee() != null ? user.getEmployee().getEmployeeId() : null)
                    .timestamp(LocalDateTime.now())
                    .ipAddress(resolveIpAddress(request))
                    .device(resolveDevice(request))
                    .location(resolveLocation(request))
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

    private String resolveIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "127.0.0.1";
        }

        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }

        return request.getRemoteAddr();
    }

    private String resolveDevice(HttpServletRequest request) {
        if (request == null) {
            return "SYSTEM";
        }

        String device = request.getHeader("X-Device");
        if (device != null && !device.isBlank()) {
            return device;
        }

        String userAgent = request.getHeader("User-Agent");
        return userAgent != null && !userAgent.isBlank() ? userAgent : "UNKNOWN";
    }

    private String resolveLocation(HttpServletRequest request) {
        if (request == null) {
            return "SYSTEM";
        }

        String headerLocation = request.getHeader("X-Location");
        if (headerLocation != null && !headerLocation.isBlank()) {
            return headerLocation;
        }

        String locationName = firstNonBlank(
                request.getHeader("X-Location-Name"),
                request.getParameter("locationName"));
        String latitude = firstNonBlank(
                request.getHeader("X-Latitude"),
                request.getParameter("latitude"));
        String longitude = firstNonBlank(
                request.getHeader("X-Longitude"),
                request.getParameter("longitude"));

        String coordinates = latitude != null && longitude != null
                ? latitude + "," + longitude
                : null;

        if (locationName != null && coordinates != null) {
            return locationName + " (" + coordinates + ")";
        }

        return firstNonBlank(locationName, coordinates, "UNKNOWN");
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
