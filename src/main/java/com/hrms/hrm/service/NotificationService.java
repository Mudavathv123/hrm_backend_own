package com.hrms.hrm.service;

import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.dto.NotificationResponseDto;


import java.util.List;
import java.util.UUID;

public interface NotificationService {

    List<NotificationResponseDto> getUnreadNotifications(UUID employeeId);

    NotificationResponseDto sendNotification(NotificationRequestDto req);

    List<NotificationResponseDto> getNotificationsForUser(UUID employeeId);

    NotificationResponseDto markAsRead(UUID notificationId);

<<<<<<< HEAD
    void markAllAsRead(UUID employeeId);

    long getUnreadCount(UUID employeeId);

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    void deleteNotification(UUID id);

}
