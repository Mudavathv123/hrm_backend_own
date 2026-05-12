package com.hrms.hrm.repository;


import com.hrms.hrm.model.ChatParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatParticipantRepository
        extends JpaRepository<ChatParticipant, UUID> {

    List<ChatParticipant>
    findByEmployeeId(UUID employeeId);
}