package com.hrms.hrm.repository;

import com.hrms.hrm.model.ChatAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ChatAttachmentRepository extends JpaRepository<ChatAttachment, UUID> {

    Optional<ChatAttachment> findFirstByDownloadUrlContaining(String fileName);
}
