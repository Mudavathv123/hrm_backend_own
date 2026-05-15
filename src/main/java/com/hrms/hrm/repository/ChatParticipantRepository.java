package com.hrms.hrm.repository;


import com.hrms.hrm.model.ChatParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ChatParticipantRepository
        extends JpaRepository<ChatParticipant, UUID> {

    List<ChatParticipant>
    findByEmployeeId(UUID employeeId);

    @Modifying
    @Query("DELETE FROM ChatParticipant p WHERE p.room.id = :roomId")
    void deleteByRoomId(@Param("roomId") UUID roomId);
}