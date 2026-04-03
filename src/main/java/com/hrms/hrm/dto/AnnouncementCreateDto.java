package com.hrms.hrm.dto;

import com.hrms.hrm.model.Announcement;
import com.hrms.hrm.model.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class AnnouncementCreateDto {

    @NotBlank(message = "Title is mandatory")
    private String title;

    @NotBlank(message = "Message is mandatory")
    private String message;

    @NotNull(message = "Expiry date is mandatory")
    private LocalDateTime expiryDate;

    private Set<User.Role> targetRoles;

    private Announcement.Priority priority;

    private Announcement.Category category;

    private UUID departmentId;
}
