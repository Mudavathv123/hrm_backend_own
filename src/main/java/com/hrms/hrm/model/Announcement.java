package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "announcements")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String message;

    private LocalDateTime createdAt;

    private LocalDateTime expiryDate;

    private UUID createdBy;

    private String createdByName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "announcement_target_roles", joinColumns = @JoinColumn(name = "announcement_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<User.Role> targetRoles;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Priority priority = Priority.NORMAL;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Category category = Category.GENERAL;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    private UUID departmentId;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.isActive == null) {
            this.isActive = true;
        }
        if (this.priority == null) {
            this.priority = Priority.NORMAL;
        }
        if (this.category == null) {
            this.category = Category.GENERAL;
        }
    }

    public enum Priority {
        LOW, NORMAL, HIGH, URGENT
    }

    public enum Category {
        GENERAL, HR_POLICY, EVENT, HOLIDAY, SYSTEM, ACHIEVEMENT
    }

}
