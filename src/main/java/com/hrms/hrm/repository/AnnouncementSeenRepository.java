package com.hrms.hrm.repository;

import com.hrms.hrm.model.AnnouncementSeen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AnnouncementSeenRepository extends JpaRepository<AnnouncementSeen, UUID> {

    boolean existsByAnnouncementIdAndEmployeeId(UUID announcementId, UUID employeeId);
}
