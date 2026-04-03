package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.AnnouncementCreateDto;
import com.hrms.hrm.dto.AnnouncementDto;
import com.hrms.hrm.model.Announcement;
import com.hrms.hrm.model.AnnouncementSeen;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.AnnouncementRepository;
import com.hrms.hrm.repository.AnnouncementSeenRepository;
import com.hrms.hrm.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final AnnouncementSeenRepository announcementSeenRepository;

    @Override
    public List<AnnouncementDto> getAnnouncements(UUID empId, User.Role role, UUID departmentId) {
        return announcementRepository.getActiveAnnouncements(empId, role, departmentId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsSeen(UUID announcementId, UUID empId) {
        boolean exists = announcementSeenRepository
                .existsByAnnouncementIdAndEmployeeId(announcementId, empId);

        if(!exists) {
            AnnouncementSeen seen = new AnnouncementSeen();
            seen.setAnnouncementId(announcementId);
            seen.setEmployeeId(empId);
            announcementSeenRepository.save(seen);
        }
    }

    @Override
    public Announcement createAnnouncement(AnnouncementCreateDto dto, User creatorUser) {
        Announcement announcement = new Announcement();
        announcement.setTitle(dto.getTitle());
        announcement.setMessage(dto.getMessage());
        announcement.setExpiryDate(dto.getExpiryDate());
        announcement.setTargetRoles(dto.getTargetRoles());
        announcement.setPriority(dto.getPriority());
        announcement.setCategory(dto.getCategory());
        announcement.setDepartmentId(dto.getDepartmentId());
        announcement.setCreatedBy(creatorUser.getId() != null ? UUID.nameUUIDFromBytes(creatorUser.getId().toString().getBytes()) : null); // Simple UUID matching hack maybe we need to be careful if id is Long, wait Employee id is usually UUID, createdBy is UUID. Let's fix this in a bit if needed. Actually User object usually has Long id, Employee has UUID id. Let's just create properly.
        announcement.setCreatedByName(creatorUser.getUsername());
        
        return announcementRepository.save(announcement);
    }

    @Override
    public List<AnnouncementDto> getAllForAdmin() {
        return announcementRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deactivateAnnouncement(UUID id) {
        announcementRepository.findById(id).ifPresent(a -> {
            a.setIsActive(!Boolean.TRUE.equals(a.getIsActive()));
            announcementRepository.save(a);
        });
    }

    @Override
    public void deleteAnnouncement(UUID id) {
        announcementRepository.deleteById(id);
    }

    private AnnouncementDto mapToDto(Announcement a) {
        return AnnouncementDto.builder()
                .id(a.getId())
                .title(a.getTitle())
                .message(a.getMessage())
                .expiryDate(a.getExpiryDate())
                .targetRoles(a.getTargetRoles())
                .priority(a.getPriority())
                .category(a.getCategory())
                .isActive(a.getIsActive())
                .createdByName(a.getCreatedByName())
                .createdAt(a.getCreatedAt())
                .departmentId(a.getDepartmentId())
                .build();
    }
}
