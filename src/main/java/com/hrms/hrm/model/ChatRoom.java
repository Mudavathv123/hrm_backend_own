package com.hrms.hrm.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "chat_rooms",
        indexes = {
                @Index(name = "idx_chat_room_type", columnList = "room_type")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoom {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 120)
    private String roomName;

    @Column(nullable = false, length = 30)
    private String roomType;

    @Column(nullable = false)
    private UUID createdByEmployeeId;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Builder.Default
    private Boolean active = true;

    @OneToMany(
            mappedBy = "room",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JsonManagedReference("chat-room-participants")
    @Builder.Default
    private List<ChatParticipant> participants =
            new ArrayList<>();
}
