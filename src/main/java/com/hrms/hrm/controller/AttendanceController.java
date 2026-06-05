package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
<<<<<<< HEAD
import com.hrms.hrm.dto.*;
=======
import com.hrms.hrm.dto.AttendanceResponseDto;
import com.hrms.hrm.dto.MonthlySummaryDto;
import com.hrms.hrm.dto.WeeklyAdminResponseDto;
import com.hrms.hrm.dto.WeeklySummaryDto;
import com.hrms.hrm.dto.WeeklyTimelineDto;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.service.AttendanceService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

        private final AttendanceService attendanceService;

        @PostMapping("/check-in/{employeeId}")
        public ResponseEntity<ApiResponse<AttendanceResponseDto>> checkIn(
                        @PathVariable("employeeId") UUID employeeId,
                        @RequestParam Double latitude,
                        @RequestParam Double longitude,
                        @RequestParam String locationName) {
                return ResponseEntity.ok(ApiResponse.success(
                                attendanceService.checkIn(employeeId, latitude, longitude, locationName),
                                "check in successful"));
        }

<<<<<<< HEAD
        @PutMapping("/update")
        @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
        public ResponseEntity<AttendanceResponseDto> updateAttendance(
                @RequestBody UpdateAttendanceRequest request) {

                return ResponseEntity.ok(attendanceService.updateAttendance(request));
        }

        @PostMapping("/check-out/{employeeId}")
        public ResponseEntity<ApiResponse<AttendanceResponseDto>> checkOut(
                        @PathVariable("employeeId") UUID employeeId,
                        @RequestParam(required = false) Double latitude,
                        @RequestParam(required = false) Double longitude,
                        @RequestParam(required = false) String locationName) {
                return ResponseEntity.ok(
                                ApiResponse.success(attendanceService.checkOut(employeeId, latitude, longitude, locationName), "check out successful"));
        }

        @PostMapping("/force-checkout/{employeeId}")
        @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
        public ResponseEntity<ApiResponse<AttendanceResponseDto>> forceCheckout(@PathVariable UUID employeeId) {
                return ResponseEntity.ok(
                        ApiResponse.success(attendanceService.forceCheckout(employeeId), "Force checkout successful")
                );
        }

        @GetMapping("/today/{employeeId:[0-9a-fA-F-]{36}}")
=======
        @PostMapping("/check-out/{employeeId}")
        public ResponseEntity<ApiResponse<AttendanceResponseDto>> checkOut(
                        @PathVariable("employeeId") UUID employeeId) {
                return ResponseEntity.ok(
                                ApiResponse.success(attendanceService.checkOut(employeeId), "check out successful"));
        }

        @GetMapping("/today/{employeeId}")
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        public ResponseEntity<ApiResponse<AttendanceResponseDto>> getTodayAttendanceByEmployee(
                        @PathVariable("employeeId") UUID employeeId) {
                return ResponseEntity.ok(ApiResponse.success(attendanceService.getTodayAttendanceByEmployee(employeeId),
                                "fetched today employee attendance success"));
        }

        @GetMapping("/today")
        public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getTodayAttendance() {
                return ResponseEntity
                                .ok(ApiResponse.success(attendanceService.getTodayAttendance(),
                                                "fetched today attendance success"));
        }

        @GetMapping("/history/{employeeId}")
        public ResponseEntity<ApiResponse<Page<AttendanceResponseDto>>> getHistory(
                        @PathVariable("employeeId") UUID employeeId,
                        @RequestParam(name = "year", required = false) Integer year,
                        @RequestParam(name = "month", required = false) Integer month,
                        @RequestParam(name = "page", defaultValue = "0") int page,
                        @RequestParam(name = "size", defaultValue = "10") int size) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                attendanceService.getAttendanceHistory(
                                                                employeeId,
                                                                year,
                                                                month,
                                                                page,
                                                                size),
                                                "Attendance history fetched successfully"));
        }

        @GetMapping("/monthly/{employeeId}")
        public ResponseEntity<ApiResponse<MonthlySummaryDto>> getMonthlyAttendance(
                        @PathVariable("employeeId") UUID employeeId,
                        @RequestParam(required = false) Integer year,
                        @RequestParam(required = false) Integer month) {

                MonthlySummaryDto response = attendanceService
                                .getMonthlyAttendance(employeeId, year, month);

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                response,
                                                "Monthly attendance fetched successfully"));
        }

        @GetMapping("/by-date")
        public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByDate(
                        @RequestParam("date") String date) {
                return ResponseEntity.ok(ApiResponse.success(attendanceService.getAttendanceByDate(date),
                                "selected date attendance fetched success"));
        }

        @GetMapping("/by-date/me")
        @PreAuthorize("hasRole('EMPLOYEE')")
        public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getMyAttendanceByDate(
                        @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,

                        Authentication authentication) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                attendanceService.getMyAttendanceByDate(authentication, date),
                                                "My attendance fetched successfully"));
        }

        @GetMapping("/weekly/timeline")
        public ResponseEntity<ApiResponse<List<WeeklyTimelineDto>>> getWeeklyTimeline(
                        @RequestParam("weekStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,

                        @RequestParam(value = "employeeId", required = false) UUID employeeId,
                        Authentication authentication) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                attendanceService.getWeeklyTimeline(authentication, employeeId,
                                                                weekStart),
                                                "Weekly timeline fetched"));
        }

        @GetMapping("/weekly")
        public ResponseEntity<ApiResponse<WeeklyAdminResponseDto>> getWeeklyAttendance(
                        @RequestParam("weekStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                attendanceService.getWeeklyAttendance(null, weekStart),
                                                "weekly attendance fetched"));
        }

        @GetMapping("/weekly/{employeeId}")
        public ResponseEntity<?> getWeeklyAttendanceByEmployee(
                        @PathVariable("employeeId") UUID employeeId,
                        @RequestParam("weekStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
                return ResponseEntity.ok(
                                attendanceService.getWeeklyAttendance(employeeId, weekStart));
        }

        @GetMapping("/monthly")
        public ResponseEntity<ApiResponse<MonthlySummaryDto>> getMonthlyAttendance(
                        @RequestParam("year") int year,
                        @RequestParam("month") int month,
                        @RequestParam(value = "employeeId", required = false) UUID employeeId) {

                if (month < 1 || month > 12) {
                        throw new IllegalArgumentException("Month must be between 1 and 12");
                }

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                attendanceService.getMonthlyAttendance(employeeId, year, month),
                                                "monthly attendance fetched"));
        }

        @GetMapping("/monthly/all")
        public ResponseEntity<ApiResponse<MonthlySummaryDto>> getAllMonthlyAttendance(
                        @RequestParam("year") int year,
                        @RequestParam("month") int month) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                attendanceService.getAllMonthlyAttendance(year, month),
                                                "All employees monthly attendance fetched"));
        }

        @GetMapping("/monthly/employee/{employeeId}")
        public ResponseEntity<?> getMonthlyAttendanceByEmployee(
                        @PathVariable("employeeId") UUID employeeId,

                        @RequestParam("year") int year,
                        @RequestParam("month") int month) {
                return ResponseEntity.ok(
                                attendanceService.getMonthlyAttendance(employeeId, year, month));
        }

        @GetMapping("/summary/me")
        @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
        public ApiResponse<WeeklySummaryDto> myWeeklySummary(
                        @RequestParam("weekStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,
                        @RequestParam(value = "employeeId", required = false) UUID employeeId,
                        Authentication auth) {

                if (employeeId != null) {
                        return ApiResponse.success(
                                        attendanceService.getEmployeeWeeklySummary(employeeId, weekStart),
                                        "Employee weekly summary");
                }

                return ApiResponse.success(
                                attendanceService.getMyWeeklySummary(auth, weekStart),
                                "My weekly summary");
        }

        @GetMapping("/summary/all")
        public ApiResponse<WeeklyAdminResponseDto> allWeeklySummary(
                        @RequestParam("weekStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {

                return ApiResponse.success(
                                attendanceService.getAllWeeklySummary(weekStart),
                                "All employees weekly summary");
        }

        @GetMapping("/timeline/me")
        public ApiResponse<List<WeeklyTimelineDto>> myTimeline(
                        @RequestParam("weekStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,
                        Authentication auth) {

                return ApiResponse.success(
                                attendanceService.getMyTimeline(auth, weekStart),
                                "My weekly timeline");
        }

        @GetMapping("/timeline/all")
        public ApiResponse<List<WeeklyTimelineDto>> allTimeline(
                        @RequestParam("weekStart") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,

                        @RequestParam(required = false) UUID employeeId) {

                return ApiResponse.success(
                                attendanceService.getAllTimelines(weekStart, employeeId),
                                "All weekly timelines");
        }

<<<<<<< HEAD
        @GetMapping("/today/all-employees")
        public ResponseEntity<List<EmployeeTodayDto>> getAllEmployeesToday() {
                return ResponseEntity.ok(attendanceService.getAllEmployeesTodayStatus());
        }


        @DeleteMapping("/delete")
        @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
        public ResponseEntity<ApiResponse<String>> deleteAttendance(
                @RequestParam UUID employeeId,
                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

                attendanceService.deleteAttendance(employeeId, date);

                return ResponseEntity.ok(
                        ApiResponse.success("Attendance deleted successfully"));
        }

        @PostMapping("/monthly/add")
        @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
        public ResponseEntity<ApiResponse<String>> addEmployeeMonthlyAttendance(
                @RequestBody MonthlyAttendanceRequest request) {

                attendanceService.addEmployeeMonthlyAttendance(request);

                return ResponseEntity.ok(
                        ApiResponse.success("Monthly attendance added successfully"));
        }


=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
