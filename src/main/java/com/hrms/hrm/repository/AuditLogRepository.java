package com.hrms.hrm.repository;

import com.hrms.hrm.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    org.springframework.data.domain.Page<AuditLog> findByModuleOrderByTimestampDesc(String module, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<AuditLog> findAllByOrderByTimestampDesc(org.springframework.data.domain.Pageable pageable);
    
    List<AuditLog> findByModuleOrderByTimestampDesc(String module);
    List<AuditLog> findAllByOrderByTimestampDesc();
}
