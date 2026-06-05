package com.hrms.hrm.service;

<<<<<<< HEAD
import com.hrms.hrm.dto.*;
=======
import com.hrms.hrm.dto.AttendanceResponseDto;
import com.hrms.hrm.dto.MonthlySummaryDto;
import com.hrms.hrm.dto.WeeklyAdminResponseDto;
import com.hrms.hrm.dto.WeeklySummaryDto;
import com.hrms.hrm.dto.WeeklyTimelineDto;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

public interface AttendanceService {

    AttendanceResponseDto checkIn(UUID employeeId, Double latitude, Double longitude, String locationName);

<<<<<<< HEAD
    AttendanceResponseDto checkOut(UUID employeeId, Double latitude, Double longitude, String locationName);

    AttendanceResponseDto forceCheckout(UUID employeeId);
=======
    AttendanceResponseDto checkOut(UUID employeeId);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    AttendanceResponseDto getTodayAttendanceByEmployee(UUID employeeId);

    Page<AttendanceResponseDto> getAttendanceHistory(UUID employeeId, Integer year, Integer month, int page, int size);

    MonthlySummaryDto getMonthlyAttendance(UUID employeeId, Integer year, Integer month);

    List<AttendanceResponseDto> getTodayAttendance();

    List<AttendanceResponseDto> getAttendanceByDate(String date);

    List<AttendanceResponseDto> getMyAttendanceByDate(
            Authentication authentication,
            LocalDate date);

    WeeklyAdminResponseDto getWeeklyAttendance(UUID employeeId, LocalDate weekStart);

    void autoCheckoutEndOfDay();

<<<<<<< HEAD
    void notifyPendingCheckoutEmployees();

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    List<WeeklyTimelineDto> getWeeklyTimeline(
            Authentication auth,
            UUID employeeId,
            LocalDate weekStart);

    WeeklyAdminResponseDto getAllWeeklySummary(LocalDate weekStart);

    List<WeeklyTimelineDto> getMyTimeline(Authentication auth, LocalDate weekStart);

    List<WeeklyTimelineDto> getAllTimelines(LocalDate weekStart, UUID employeeId);

    WeeklySummaryDto getMyWeeklySummary(Authentication auth, LocalDate weekStart);

    MonthlySummaryDto getAllMonthlyAttendance(int year, int month);

    WeeklySummaryDto getEmployeeWeeklySummary(UUID employeeId, LocalDate weekStart);

<<<<<<< HEAD

    List<EmployeeTodayDto> getAllEmployeesTodayStatus();


    AttendanceResponseDto updateAttendance(UpdateAttendanceRequest request);

    void deleteAttendance(UUID employeeId, LocalDate date);

    void addEmployeeMonthlyAttendance(MonthlyAttendanceRequest request);

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
