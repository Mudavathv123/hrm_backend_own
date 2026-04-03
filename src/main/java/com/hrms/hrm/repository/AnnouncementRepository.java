package com.hrms.hrm.repository;

import com.hrms.hrm.model.Announcement;
import com.hrms.hrm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, UUID> {

    @Query("""
           SELECT a FROM Announcement a 
           WHERE a.expiryDate > CURRENT_TIMESTAMP
           AND a.isActive = true
           AND (a.departmentId IS NULL OR a.departmentId = :departmentId)
           AND (a.targetRoles IS EMPTY OR :role MEMBER OF a.targetRoles)
           AND a.id NOT IN (
                SELECT s.announcementId FROM AnnouncementSeen s
                WHERE s.employeeId = :empId
           )
           ORDER BY a.createdAt DESC
            """)
    List<Announcement> getActiveAnnouncements(
            @Param("empId") UUID empId, 
            @Param("role") User.Role role, 
            @Param("departmentId") UUID departmentId);

    List<Announcement> findAllByOrderByCreatedAtDesc();

    long countByIsActiveTrue();
}
