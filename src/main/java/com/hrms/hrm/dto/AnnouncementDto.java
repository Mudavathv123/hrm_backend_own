package com.hrms.hrm.dto;

import com.hrms.hrm.model.Announcement;
import com.hrms.hrm.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnnouncementDto {

    private UUID id;
    private String title;
    private String message;
    private LocalDateTime expiryDate;
    private Set<User.Role> targetRoles;
    private Announcement.Priority priority;
    private Announcement.Category category;
    private Boolean isActive;
    private String createdByName;
    private LocalDateTime createdAt;
    private UUID departmentId;

}
