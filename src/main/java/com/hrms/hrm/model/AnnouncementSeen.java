package com.hrms.hrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "announcement_seen",
    uniqueConstraints = @UniqueConstraint(columnNames = {"announcementId", "employeeId"}))
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnnouncementSeen {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private UUID announcementId;
    private UUID employeeId;

    private LocalDateTime seenAt;

    @PrePersist
    public  void onCreate() {
        this.seenAt = LocalDateTime.now();
    }

}
