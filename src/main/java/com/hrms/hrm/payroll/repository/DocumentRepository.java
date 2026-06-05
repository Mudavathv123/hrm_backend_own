package com.hrms.hrm.payroll.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.hrms.hrm.payroll.model.Document;

@Repository
public interface DocumentRepository  extends JpaRepository<Document, UUID> {

    List<Document> findByEmployeeId(UUID employeeId);

    @Modifying
    @Transactional
    @Query(value = "UPDATE documents SET download_count = 0 WHERE download_count IS NULL", nativeQuery = true)
    int normalizeNullDownloadCounts();
}
