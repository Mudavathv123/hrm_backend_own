package com.hrms.hrm.controller;

import com.hrms.hrm.dto.AnnouncementCreateDto;
import com.hrms.hrm.dto.AnnouncementDto;
import com.hrms.hrm.model.Announcement;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.AnnouncementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final UserRepository userRepository;

    @GetMapping(value = {"", "/"})
    public List<AnnouncementDto> getAnnouncements(@RequestParam("empId") UUID empId, 
            @RequestParam(value = "role", required = false) User.Role role,
            @RequestParam(value = "departmentId", required = false) UUID departmentId) {
        return announcementService.getAnnouncements(empId, role, departmentId);
    }

    @PostMapping("/{id}/seen")
    public String markSeen(@PathVariable("id") UUID announcementId, @RequestParam("empId") UUID empId) {
        announcementService.markAsSeen(announcementId, empId);
        return "Marked as read";
    }

    @GetMapping("/all")
    public List<AnnouncementDto> getAllForAdmin() {
        return announcementService.getAllForAdmin();
    }

    // created announcements from this api
    @PostMapping(value = {"", "/"})
    public Announcement create(@Valid @RequestBody AnnouncementCreateDto dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        if (auth != null && auth.getPrincipal() instanceof UserDetails) {
            String email = ((UserDetails) auth.getPrincipal()).getUsername();
            currentUser = userRepository.findByEmail(email).orElse(null);
        }

        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }

        return announcementService.createAnnouncement(dto, currentUser);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivate(@PathVariable("id") UUID id) {
        announcementService.deactivateAnnouncement(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") UUID id) {
        announcementService.deleteAnnouncement(id);
    }
}
