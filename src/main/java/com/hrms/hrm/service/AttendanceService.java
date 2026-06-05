package com.hrms.hrm.service;

import com.hrms.hrm.dto.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

public interface AttendanceService {

    AttendanceResponseDto checkIn(UUID employeeId, Double latitude, Double longitude, String locationName);

    AttendanceResponseDto checkOut(UUID employeeId, Double latitude, Double longitude, String locationName);

    AttendanceResponseDto forceCheckout(UUID employeeId);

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

    void notifyPendingCheckoutEmployees();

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


    List<EmployeeTodayDto> getAllEmployeesTodayStatus();


    AttendanceResponseDto updateAttendance(UpdateAttendanceRequest request);

    void deleteAttendance(UUID employeeId, LocalDate date);

    void addEmployeeMonthlyAttendance(MonthlyAttendanceRequest request);

}
