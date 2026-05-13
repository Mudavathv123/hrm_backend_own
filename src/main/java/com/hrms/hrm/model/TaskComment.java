package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskComment {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String message;

    private String role;

    @Enumerated(EnumType.STRING)
    private CommentType type;

    @Builder.Default
    private Boolean edited = false;

    private Instant updatedAt;

    private Instant createdAt;

    @ManyToOne
    private Task task;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_to_id")
    private TaskComment replyTo;

    @Builder.Default
    private Boolean seen = false;


    @OneToMany(mappedBy = "comment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FileAttachment> attachments;

    public enum CommentType {
        UPDATE,
        FEEDBACK
    }
}
