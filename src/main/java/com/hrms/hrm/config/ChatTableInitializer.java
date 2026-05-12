package com.hrms.hrm.config;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatTableInitializer {

    private final EntityManager entityManager;

    @PostConstruct
    @Transactional
    public void init() {

        entityManager.createNativeQuery("""
            CREATE TABLE IF NOT EXISTS chat_rooms (
                id BINARY(16) PRIMARY KEY,
                room_name VARCHAR(255) NOT NULL,
                room_type VARCHAR(50) NOT NULL,
                created_by UUID NULL,
                created_at DATETIME
            )
        """).executeUpdate();

        entityManager.createNativeQuery("""
            CREATE TABLE IF NOT EXISTS chat_messages (
                id BINARY(16) PRIMARY KEY,
                room_id BINARY(16) NOT NULL,
                sender_employee_id BINARY(16) NOT NULL,
                sender_name VARCHAR(255),
                message LONGTEXT,
                edited BOOLEAN,
                deleted BOOLEAN,
                created_at DATETIME
            )
        """).executeUpdate();

        entityManager.createNativeQuery("""
            CREATE TABLE IF NOT EXISTS chat_participants (
                id BINARY(16) PRIMARY KEY,
                room_id BINARY(16) NOT NULL,
                employee_id BINARY(16) NOT NULL,
                is_admin BOOLEAN
            )
        """).executeUpdate();

        entityManager.createNativeQuery("""
            CREATE TABLE IF NOT EXISTS chat_attachments (
                id BINARY(16) PRIMARY KEY,
                message_id BINARY(16) NOT NULL,
                file_name VARCHAR(255),
                file_type VARCHAR(255),
                download_url TEXT
            )
        """).executeUpdate();

        System.out.println("Chat tables initialized");
    }
}