package com.hrms.hrm.repository;

import com.hrms.hrm.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRoomRepository
        extends JpaRepository<ChatRoom, UUID> {

    @Query("""
            SELECT DISTINCT r
            FROM ChatRoom r
            LEFT JOIN FETCH r.participants p
            WHERE r.active = true
              AND r.id IN (
                SELECT cp.room.id
                FROM ChatParticipant cp
                WHERE cp.employeeId = :employeeId
            )
            ORDER BY r.createdAt DESC
            """)
    List<ChatRoom> findAllForEmployee(@Param("employeeId") UUID employeeId);

    @Query("""
            SELECT DISTINCT r
            FROM ChatRoom r
            LEFT JOIN FETCH r.participants p
            WHERE r.roomType = 'DIRECT'
              AND r.active = true
              AND EXISTS (
                    SELECT 1
                    FROM ChatParticipant cp1
                    WHERE cp1.room = r
                      AND cp1.employeeId = :firstEmployeeId
              )
              AND EXISTS (
                    SELECT 1
                    FROM ChatParticipant cp2
                    WHERE cp2.room = r
                      AND cp2.employeeId = :secondEmployeeId
              )
              AND (
                    SELECT COUNT(cp3)
                    FROM ChatParticipant cp3
                    WHERE cp3.room = r
              ) = 2
            """)
    Optional<ChatRoom> findDirectRoomBetweenEmployees(
            @Param("firstEmployeeId") UUID firstEmployeeId,
            @Param("secondEmployeeId") UUID secondEmployeeId
    );
}
