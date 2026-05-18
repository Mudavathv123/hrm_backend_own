package com.hrms.hrm.repository;

import com.hrms.hrm.model.ChatMessage;
import com.hrms.hrm.model.ChatReaction;
import com.hrms.hrm.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatReactionRepository extends JpaRepository<ChatReaction, UUID> {

        Optional<ChatReaction> findByMessageAndEmployee(ChatMessage message, Employee employee);
}
