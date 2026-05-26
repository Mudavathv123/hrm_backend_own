package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "action", nullable = false)
    private String action; // e.g., CREATE, UPDATE, DELETE, LOGIN

    @Column(name = "module", nullable = false)
    private String module; // e.g., PERFORMANCE, PROJECTS, ONBOARDING, OFFBOARDING, EMPLOYEES

    @Column(name = "details", columnDefinition = "TEXT")
    private String details; // JSON or descriptive string of changes

    @Column(name = "performer_id")
    private Long performerId; // User.id

    @Column(name = "performer_name")
    private String performerName;

    @Column(name = "performer_employee_code")
    private String performerEmployeeCode;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "device", columnDefinition = "TEXT")
    private String device;

    @Column(name = "location", columnDefinition = "TEXT")
    private String location;
}
