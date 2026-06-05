package com.hrms.hrm.config;

import com.hrms.hrm.model.Attendance;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.repository.AttendanceRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.service.impl.AttendanceServiceImpl;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AttendanceScheduler {

    private final AttendanceServiceImpl attendanceService;

    // Run every day at 23:59
<<<<<<< HEAD

    @Scheduled(cron = "0 0 20 * * ?", zone = "Asia/Kolkata")
    public void autoCheckoutDaily() {
        // log.info("AUTO CHECKOUT STARTED");
        attendanceService.autoCheckoutEndOfDay();
    }

    @Scheduled(cron = "0 30 18 * * ?")
    public void sendCheckoutReminder() {
        attendanceService.notifyPendingCheckoutEmployees();
    }

}
=======
    @Scheduled(cron = "0 59 23 * * ?")
    public void autoCheckoutDaily() {
        attendanceService.autoCheckoutEndOfDay();
    }

}

    
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
