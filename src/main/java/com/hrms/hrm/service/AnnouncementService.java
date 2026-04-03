package com.hrms.hrm.service;

import com.hrms.hrm.dto.AnnouncementCreateDto;
import com.hrms.hrm.dto.AnnouncementDto;
import com.hrms.hrm.model.Announcement;
import com.hrms.hrm.model.User;

import java.util.List;
import java.util.UUID;

public interface AnnouncementService {
    List<AnnouncementDto> getAnnouncements(UUID empId, User.Role role, UUID departmentId);

    void markAsSeen(UUID announcementId, UUID empId);

    Announcement createAnnouncement(AnnouncementCreateDto dto, User creatorUser);

    List<AnnouncementDto> getAllForAdmin();

    void deactivateAnnouncement(UUID id);

    void deleteAnnouncement(UUID id);
}
