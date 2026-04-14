package com.hrms.hrm.repository;

import com.hrms.hrm.model.AiLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AiLogRepository extends JpaRepository<AiLog, UUID> {
    List<AiLog> findByTypeOrderByCreatedAtDesc(String type);
}
