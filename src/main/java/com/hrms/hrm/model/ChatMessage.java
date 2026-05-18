package com.hrms.hrm.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "chat_messages",
        indexes = {
                @Index(name = "idx_chat_room", columnList = "room_id"),
                @Index(name = "idx_chat_created", columnList = "created_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "room_id",
            nullable = false
    )
    @JsonIgnore
    private ChatRoom room;

    @Column(nullable = false)
    private UUID senderEmployeeId;

    @Column(nullable = false, length = 120)
    private String senderName;

    @Column(
            nullable = false,
            columnDefinition = "LONGTEXT"
    )
    private String message;

    @Builder.Default
    private Boolean edited = false;

    @Builder.Default
    private Boolean deleted = false;

    @Builder.Default
    private Boolean seen = false;

    private LocalDateTime editedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(
            mappedBy = "message",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JsonManagedReference("chat-message-attachments")
    @Builder.Default
    private List<ChatAttachment> attachments =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "message",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JsonManagedReference("chat-message-reactions")
    @Builder.Default
    private List<ChatReaction> reactions =
            new ArrayList<>();
}
