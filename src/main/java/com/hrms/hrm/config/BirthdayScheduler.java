package com.hrms.hrm.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BirthdayScheduler {

    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void sendBirthdayNotifications() {

        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        int day = today.getDayOfMonth();

        List<Employee> employees =
                employeeRepository.findBirthdaysByMonth(month);

        for (Employee emp : employees) {

            if (emp.getDateOfBirth() == null) continue;

            if (emp.getDateOfBirth().getDayOfMonth() == day) {

                notificationService.sendNotification(
                        NotificationRequestDto.builder()
                                .type("BIRTHDAY")
                                .date(today)
                                .title("🎂 Happy Birthday!")
                                .message("Wish " + emp.getFirstName()
                                        + " a very happy birthday!")
                                .senderId(null)
                                .targetRole("ROLE_ADMIN")
                                .build());
            }
        }
    }
}