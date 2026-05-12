package com.hrms.hrm.config;


import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatTableMigration {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void migrateChatTables() {

        try {

            jdbcTemplate.execute(
                    "DROP TABLE IF EXISTS chat_attachments"
            );

            jdbcTemplate.execute(
                    "DROP TABLE IF EXISTS chat_messages"
            );

            jdbcTemplate.execute(
                    "DROP TABLE IF EXISTS chat_participants"
            );

            jdbcTemplate.execute(
                    "DROP TABLE IF EXISTS chat_rooms"
            );

            System.out.println(
                    "Old chat tables dropped successfully"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}