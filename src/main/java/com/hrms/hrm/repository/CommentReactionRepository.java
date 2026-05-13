package com.hrms.hrm.repository;

import com.hrms.hrm.model.CommentReaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CommentReactionRepository
        extends JpaRepository<CommentReaction, UUID> {
}