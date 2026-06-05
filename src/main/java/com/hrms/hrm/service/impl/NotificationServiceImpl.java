package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.dto.NotificationResponseDto;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.Notification;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.NotificationRepository;
<<<<<<< HEAD
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.FcmService;
import com.hrms.hrm.service.NotificationService;
import com.hrms.hrm.model.User;
=======
import com.hrms.hrm.service.NotificationService;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final EmployeeRepository employeeRepository;
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
<<<<<<< HEAD
    private final FcmService fcmService;
    private final UserRepository userRepository;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    @Override
    @Transactional
    public NotificationResponseDto sendNotification(NotificationRequestDto req) {

        Employee sender = null;
        if (req.getSenderId() != null) {
            sender = employeeRepository.findById(req.getSenderId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Sender with ID: " + req.getSenderId() + " not found"));
        }

        Employee receiver = null;
        if (req.getReceiverId() != null) {
            receiver = employeeRepository.findById(req.getReceiverId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Receiver with ID: " + req.getReceiverId() + " not found"));
        }

        Notification.NotificationType notificationType;
        try {
            notificationType = Notification.NotificationType.valueOf(req.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid notification type: {}", req.getType());
<<<<<<< HEAD
            throw new IllegalArgumentException("Invalid notification type. Must be one of: " +
                    java.util.Arrays.toString(Notification.NotificationType.values()));
=======
            throw new IllegalArgumentException("Invalid notification type. Must be one of: INFO, WARNING, ALERT");
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        }

        Notification.TargetRole targetRole = null;
        if (req.getTargetRole() != null) {
            try {
                targetRole = Notification.TargetRole.valueOf(req.getTargetRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid target role: {}", req.getTargetRole());
                throw new IllegalArgumentException(
                        "Invalid target role. Allowed roles: " +
                                java.util.Arrays.toString(Notification.TargetRole.values()));
<<<<<<< HEAD
=======

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
            }
        }

        LocalDateTime now = LocalDateTime.now();

        Notification n = Notification.builder()
                .title(req.getTitle())
                .message(req.getMessage())
                .type(notificationType)
                .date(req.getDate() != null ? req.getDate() : LocalDate.now())
                .read(false)
                .sender(sender)
                .receiver(receiver)
                .targetRole(targetRole)
                .createdDate(now)
<<<<<<< HEAD
                .clickAction(req.getClickAction())
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                .build();

        Notification saved = notificationRepository.save(n);

        NotificationResponseDto dto = NotificationResponseDto.fromEntity(saved);

        try {
            if (receiver != null) {
<<<<<<< HEAD
=======

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                String receiverEmail = receiver.getEmail();
                if (receiverEmail != null && !receiverEmail.isEmpty()) {
                    messagingTemplate.convertAndSendToUser(
                            receiverEmail,
                            "/queue/notifications",
                            dto);
                    log.debug("Notification sent via WebSocket to user: {}", receiverEmail);
                }
<<<<<<< HEAD

                userRepository.findByEmployee(receiver).ifPresent(user -> {
                    if (user.getFcmToken() != null && !user.getFcmToken().isEmpty()) {
                        fcmService.sendPushNotification(user.getFcmToken(), dto.getTitle(), dto.getMessage(), dto.getClickAction());
                    }
                });
            } else if (targetRole != null) {
=======
            } else if (targetRole != null) {

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                messagingTemplate.convertAndSend(
                        "/topic/notifications/" + targetRole.name(),
                        dto);
                log.debug("Notification sent via WebSocket to role: {}", targetRole.name());
<<<<<<< HEAD

                try {
                    User.Role roleEnum = User.Role.valueOf(targetRole.name());
                    List<User> targetUsers = userRepository.findByRoleAndIsActiveTrueAndFcmTokenIsNotNull(roleEnum);

                    List<String> tokens = targetUsers.stream()
                            .map(User::getFcmToken)
                            .filter(t -> t != null && !t.isBlank())
                            .collect(Collectors.toList());

                    if (!tokens.isEmpty()) {
                        fcmService.sendPushNotificationToMultiple(tokens, dto.getTitle(), dto.getMessage(), dto.getClickAction());
                    }
                } catch (IllegalArgumentException e) {
                    log.warn("Could not map TargetRole to User.Role for FCM push: {}", targetRole.name());
                }
            }
        } catch (Exception ex) {
=======
            }
        } catch (Exception ex) {

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
            log.error(
                    "Failed to send WebSocket notification (ID: {}). Message will be available via REST endpoint. Error: {}",
                    saved.getId(), ex.getMessage(), ex);
        }

        return dto;
    }

    @Override
    public List<NotificationResponseDto> getUnreadNotifications(UUID employeeId) {
<<<<<<< HEAD
=======
        // ISSUE FIXED: Validate employee ID
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        if (employeeId == null) {
            log.warn("Attempt to fetch unread notifications with null employeeId");
            return List.of();
        }

        log.debug("Fetching unread notifications for employee: {}", employeeId);
        return notificationRepository.findByReceiverIdAndReadFalse(employeeId)
                .stream()
                .map(NotificationResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationResponseDto> getNotificationsForUser(UUID employeeId) {
<<<<<<< HEAD
=======
        // ISSUE FIXED: Validate employee ID
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        if (employeeId == null) {
            log.warn("Attempt to fetch notifications with null employeeId");
            throw new ResourceNotFoundException("Employee ID cannot be null");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> {
                    log.warn("Employee not found: {}", employeeId);
                    return new ResourceNotFoundException("Employee with ID: " + employeeId + " not found");
                });

        log.debug("Fetching all notifications for employee: {}", employee.getEmail());
        return notificationRepository.findByReceiver(employee)
                .stream()
                .map(NotificationResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NotificationResponseDto markAsRead(UUID id) {
<<<<<<< HEAD
=======

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        if (id == null) {
            log.warn("Attempt to mark notification as read with null ID");
            throw new ResourceNotFoundException("Notification ID cannot be null");
        }

        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Notification not found: {}", id);
                    return new ResourceNotFoundException("Notification with ID: " + id + " not found");
                });

        n.setRead(true);
        Notification updated = notificationRepository.save(n);

        log.debug("Notification marked as read: {}", id);
        return NotificationResponseDto.fromEntity(updated);
    }

    @Override
<<<<<<< HEAD
    @Transactional
    public void markAllAsRead(UUID employeeId) {
        if (employeeId == null) {
            log.warn("Attempt to mark all notifications as read with null employeeId");
            throw new ResourceNotFoundException("Employee ID cannot be null");
        }

        int updatedCount = notificationRepository.markAllReadByReceiverId(employeeId);
        log.info("Marked {} notifications as read for employee: {}", updatedCount, employeeId);
    }

    @Override
    public long getUnreadCount(UUID employeeId) {
        if (employeeId == null) {
            log.warn("Attempt to get unread count with null employeeId");
            return 0;
        }
        return notificationRepository.countUnreadByReceiverId(employeeId);
    }

    @Override
    public void deleteNotification(UUID id) {
=======
    public void deleteNotification(UUID id) {

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        if (id == null) {
            log.warn("Attempt to delete notification with null ID");
            throw new ResourceNotFoundException("Notification ID cannot be null");
        }

        if (!notificationRepository.existsById(id)) {
            log.warn("Attempting to delete non-existent notification: {}", id);
            throw new ResourceNotFoundException("Notification with ID: " + id + " not found");
        }

        notificationRepository.deleteById(id);
        log.debug("Notification deleted: {}", id);
    }
}
