package com.hrms.hrm.repository;

import com.hrms.hrm.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, UUID> {

    List<ChatMessage>
    findByRoomIdOrderByCreatedAtAsc(
            UUID roomId
    );
}