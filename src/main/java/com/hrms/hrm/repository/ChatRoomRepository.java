package com.hrms.hrm.repository;

import com.hrms.hrm.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatRoomRepository
        extends JpaRepository<ChatRoom, UUID> {
}