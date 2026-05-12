package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "chat_participants",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "room_id",
                                "employee_id"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatParticipant {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "room_id",
            nullable = false
    )
    private ChatRoom room;

    @Column(
            name = "employee_id",
            nullable = false
    )
    private UUID employeeId;

    @Builder.Default
    private Boolean admin = false;

    private LocalDateTime joinedAt;
}