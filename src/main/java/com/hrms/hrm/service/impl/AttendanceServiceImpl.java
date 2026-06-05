package com.hrms.hrm.service.impl;

<<<<<<< HEAD
import com.hrms.hrm.dto.*;

=======
import com.hrms.hrm.dto.AttendanceResponseDto;
import com.hrms.hrm.dto.MonthlySummaryDto;
import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.dto.WeeklyAdminResponseDto;

import com.hrms.hrm.dto.WeeklyEmployeeSummaryDto;
import com.hrms.hrm.dto.WeeklySummaryDto;
import com.hrms.hrm.dto.WeeklyTimelineDto;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.error.AlreadyCheckedInException;
import com.hrms.hrm.error.AlreadyCheckedOutException;
import com.hrms.hrm.error.EmployeeResignedException;
import com.hrms.hrm.error.InactiveEmployeeException;
import com.hrms.hrm.error.InvalidLocationException;
import com.hrms.hrm.error.LocationPermissionException;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.error.UserNotFoundException;
<<<<<<< HEAD
import com.hrms.hrm.model.*;
=======
import com.hrms.hrm.model.AllowedLocation;
import com.hrms.hrm.model.Attendance;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.User;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.repository.AllowedLocationRepository;
import com.hrms.hrm.repository.AttendanceBreakRepository;
import com.hrms.hrm.repository.AttendanceRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.HolidayRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.repository.WfhPolicyRepository;
<<<<<<< HEAD
import com.hrms.hrm.service.AuditLogService;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.service.AttendanceService;
import com.hrms.hrm.service.NotificationService;
import com.hrms.hrm.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
<<<<<<< HEAD
import org.springframework.data.domain.PageImpl;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
<<<<<<< HEAD
import org.springframework.transaction.annotation.Transactional;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Slf4j
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;
    private final AttendanceBreakRepository breakRepository;
    private final UserRepository userRepository;
    private final WfhPolicyRepository wfhPolicyRepository;
    private final HolidayRepository holidayRepository;
    private final AllowedLocationRepository allowedLocationRepository;
<<<<<<< HEAD
    private final AuditLogService auditLogService;

    private static final LocalTime OFFICE_START_TIME = LocalTime.of(9, 30);
    private static final int LATE_BUFFER_MINUTES = 5;
=======

    private static final LocalTime OFFICE_START_TIME = LocalTime.of(9, 30);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    private boolean validateLocation(Double lat, Double lon) {
        List<AllowedLocation> allowedLocations = allowedLocationRepository.findAll();

        for (AllowedLocation loc : allowedLocations) {
            double distance = calculateDistance(lat, lon, loc.getLatitude(), loc.getLongitude());
            if (distance <= loc.getRadiusInMeters()) {
                return true;
            }
        }
        return false;
    }

    private double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int R = 6371000;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    // ================= CHECK IN =================
    public AttendanceResponseDto checkIn(
            UUID employeeId,
            Double latitude,
            Double longitude,
            String locationName) {

        LocalDate today = LocalDate.now();

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (!employee.getIsActive()) {
            throw new InactiveEmployeeException("Inactive employee cannot check in");
        }

        if (employee.getResignationDate() != null &&
                LocalDate.now().isAfter(employee.getResignationDate())) {
            throw new EmployeeResignedException("Employee has resigned");
        }

        Attendance attendance = attendanceRepository
                .findFirstByEmployeeIdAndDate(employeeId, today)
                .orElse(null);

<<<<<<< HEAD
        if (attendance != null &&
                attendance.getStatus() == Attendance.AttendanceStatus.ON_LEAVE) {
            throw new IllegalStateException("Cannot check in on approved leave");
        }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        if (attendance == null) {
            attendance = new Attendance();
            attendance.setEmployee(employee);
            attendance.setDate(today);
        }

        if (attendance.getCheckInTime() != null) {
            throw new AlreadyCheckedInException("Already checked in today");
        }

        boolean isWFH = wfhPolicyRepository.existsByIsGlobalTrueAndEnabledTrue()
                || wfhPolicyRepository.existsByEmployee_IdAndEnabledTrue(employeeId);

        attendance.setWorkMode(isWFH
                ? Attendance.WorkMode.WFH
                : Attendance.WorkMode.OFFICE);

        if (!isWFH) {
            if (latitude == null || longitude == null) {
                throw new LocationPermissionException(
                        "Location permission required for office check-in");
            }

            if (!validateLocation(latitude, longitude)) {
                throw new InvalidLocationException(
                        "Outside allowed office location");
            }
        }

        attendance.setCheckInTime(Instant.now());
        attendance.setStatus(Attendance.AttendanceStatus.ONLINE);
<<<<<<< HEAD
        attendance.setLate(isLate(attendance));
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        attendance.setLatitude(latitude);
        attendance.setLongitude(longitude);
        attendance.setLocationName(locationName);

        attendanceRepository.save(attendance);
<<<<<<< HEAD
        auditLogService.log("CHECK_IN", "ATTENDANCE", buildAttendanceAuditDetails("checked in", attendance));
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        return DtoMapper.toDto(attendance);
    }

    // ================= CHECK OUT =================

    @Override
<<<<<<< HEAD
    public AttendanceResponseDto checkOut(UUID employeeId, Double latitude, Double longitude, String locationName) {
=======
    public AttendanceResponseDto checkOut(UUID employeeId) {
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        Attendance attendance = getTodayAttendance(employeeId);

        Employee emp = attendance.getEmployee();

        if (!emp.getIsActive()) {
            throw new InactiveEmployeeException("Inactive employee cannot check out");
        }

        if (attendance.getCheckOutTime() != null) {
            throw new AlreadyCheckedOutException("Already checked out");
        }

        attendance.setCheckOutTime(Instant.now());
        calculateFinalAttendance(attendance);

        attendanceRepository.save(attendance);
<<<<<<< HEAD
        auditLogService.log("CHECK_OUT", "ATTENDANCE", buildAttendanceAuditDetails("checked out", attendance, latitude, longitude, locationName));
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        sendNotification(attendance.getEmployee(), "Check-Out Recorded");

        return DtoMapper.toDto(attendance);
    }

    // ================= CALCULATION =================

    private void calculateFinalAttendance(Attendance attendance) {

        long workedMinutes = Duration
                .between(attendance.getCheckInTime(), attendance.getCheckOutTime())
                .toMinutes();

        long breakMinutes = breakRepository
                .findByAttendance(attendance)
                .stream()
                .mapToLong(b -> Duration.between(b.getBreakStart(), b.getBreakEnd()).toMinutes())
                .sum();

        long netMinutes = workedMinutes - breakMinutes;

        attendance.setTotalMinutes(netMinutes);
        attendance.setBreakMinutes(breakMinutes);
        attendance.setOvertimeMinutes(Math.max(0, netMinutes - 480));
        attendance.setWorkedTime(format(netMinutes));

        if (netMinutes < 240) {
            attendance.setStatus(Attendance.AttendanceStatus.HALF_DAY);
        } else {
            attendance.setStatus(Attendance.AttendanceStatus.PRESENT);
        }
<<<<<<< HEAD

        attendance.setLate(isLate(attendance));
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }

    private String format(long minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    private boolean isLate(Attendance attendance) {

        if (attendance.getCheckInTime() == null)
            return false;

<<<<<<< HEAD
        if (attendance.getWorkMode() == Attendance.WorkMode.WFH)
            return false;

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        LocalTime checkInLocalTime = attendance.getCheckInTime()
                .atZone(ZoneId.systemDefault())
                .toLocalTime();

<<<<<<< HEAD
        LocalTime allowedTime = OFFICE_START_TIME.plusMinutes(LATE_BUFFER_MINUTES);

        return checkInLocalTime.isAfter(allowedTime);
=======
        return checkInLocalTime.isAfter(OFFICE_START_TIME);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }

    // ================= HELPERS =================

    private Attendance getTodayAttendance(UUID employeeId) {
        return attendanceRepository
                .findByEmployeeIdAndDate(employeeId, LocalDate.now())
                .orElseThrow(() -> new ResourceNotFoundException("Not checked in"));
    }

    private void sendNotification(Employee emp, String title) {
        try {
            notificationService.sendNotification(
                    NotificationRequestDto.builder()
                            .type("ATTENDANCE")
                            .date(LocalDate.now())
                            .title(title)
                            .message("Employee " + emp.getFirstName() + " " + emp.getLastName())
                            .senderId(emp.getId())
                            .targetRole("ROLE_ADMIN")
<<<<<<< HEAD
                            .clickAction("/attendance")
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                            .build());
        } catch (Exception e) {
            log.error("Notification failed", e);
        }
    }

    @Override
    public AttendanceResponseDto getTodayAttendanceByEmployee(UUID employeeId) {

        LocalDate today = LocalDate.now();

        Optional<Attendance> attendanceOpt = attendanceRepository.findByEmployeeIdAndDate(employeeId, today);

        if (attendanceOpt.isPresent()) {
            Attendance attendance = attendanceOpt.get();

            String status = attendance.getStatus() != null
                    ? attendance.getStatus().name()
                    : (attendance.getCheckInTime() != null
                            ? Attendance.AttendanceStatus.ONLINE.name()
                            : Attendance.AttendanceStatus.ABSENT.name());

            AttendanceResponseDto dto = DtoMapper.toDto(attendance);
            dto.setAttendanceStatus(status);
            return dto;
        } else {

            boolean isHoliday = holidayRepository.existsByDate(today);
            DayOfWeek day = today.getDayOfWeek();

            String status;
            if (isHoliday) {
                status = Attendance.AttendanceStatus.HOLIDAY.name();
            } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                status = Attendance.AttendanceStatus.WEEKEND.name();
            } else {
                status = Attendance.AttendanceStatus.ABSENT.name();
            }

            Employee emp = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

            return AttendanceResponseDto.builder()
                    .employeeId(emp.getId())
                    .firstName(emp.getFirstName())
                    .lastName(emp.getLastName())
                    .employeeCode(emp.getEmployeeId())
                    .date(today)
                    .attendanceStatus(status)
                    .workedTime("00:00")
                    .build();
        }
    }

    @Override
    public Page<AttendanceResponseDto> getAttendanceHistory(
            UUID employeeId,
            Integer year,
            Integer month,
            int page,
            int size) {

        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        LocalDate now = LocalDate.now();

        int targetYear = (year != null) ? year : now.getYear();
        int targetMonth = (month != null) ? month : now.getMonthValue();

        LocalDate start = LocalDate.of(targetYear, targetMonth, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        if (start.isAfter(now.withDayOfMonth(1))) {
            throw new IllegalArgumentException("Future month not allowed");
        }

<<<<<<< HEAD
        List<Attendance> records = attendanceRepository.findByEmployee_IdAndDateBetween(
                employeeId, start, end);

        Map<LocalDate, Attendance> attendanceMap = records.stream()
                .collect(Collectors.toMap(
                        Attendance::getDate,
                        a -> a,
                        (a1, a2) -> a1));

        Set<LocalDate> holidayDates = holidayRepository.findHolidayDatesBetween(start, end);

        List<AttendanceResponseDto> fullMonth = new ArrayList<>();

        Employee emp = employeeRepository.findById(employeeId).get();

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            if (date.isAfter(now))
                continue;

            Attendance attendance = attendanceMap.get(date);

            boolean isHoliday = holidayDates.contains(date);
            DayOfWeek day = date.getDayOfWeek();

            if (attendance != null) {

                String status = attendance.getStatus() != null
                        ? attendance.getStatus().name()
                        : Attendance.AttendanceStatus.ABSENT.name();

                AttendanceResponseDto dto = DtoMapper.toDto(attendance);
                dto.setAttendanceStatus(status);
                fullMonth.add(dto);

            } else {

                String status;

                if (isHoliday) {
                    status = Attendance.AttendanceStatus.HOLIDAY.name();
                } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                    status = Attendance.AttendanceStatus.WEEKEND.name();
                } else {
                    status = Attendance.AttendanceStatus.ABSENT.name();
                }

                fullMonth.add(
                        AttendanceResponseDto.builder()
                                .employeeId(emp.getId())
                                .firstName(emp.getFirstName())
                                .lastName(emp.getLastName())
                                .employeeCode(emp.getEmployeeId())
                                .date(date)
                                .attendanceStatus(status)
                                .workedTime("00:00")
                                .build());
            }
        }

        // Sort Desc
        fullMonth.sort((a, b) -> b.getDate().compareTo(a.getDate()));

        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, fullMonth.size());

        List<AttendanceResponseDto> paged = fullMonth.subList(startIndex, endIndex);

        return new PageImpl<>(paged,
                PageRequest.of(page, size),
                fullMonth.size());
=======
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "date"));

        Page<Attendance> attendancePage = attendanceRepository.findByEmployee_IdAndDateBetween(
                employeeId,
                start,
                end,
                pageable);

        return attendancePage.map(DtoMapper::toDto);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }

    @Override
    public MonthlySummaryDto getMonthlyAttendance(
            UUID employeeId,
            Integer year,
            Integer month) {

        User currentUser = getLoggedInUser();
        boolean isAdminOrHr = isAdminOrHr(currentUser);

        UUID empId = isAdminOrHr && employeeId != null
                ? employeeId
                : currentUser.getEmployee().getId();

        LocalDate now = LocalDate.now();

        int targetYear = (year != null) ? year : now.getYear();
        int targetMonth = (month != null) ? month : now.getMonthValue();

        LocalDate requestedMonth = LocalDate.of(targetYear, targetMonth, 1);

        if (requestedMonth.isAfter(now.withDayOfMonth(1))) {
            throw new IllegalArgumentException("Future month not allowed");
        }

        return calculateMonthlySummary(empId, targetYear, targetMonth);
    }

    @Override
    public MonthlySummaryDto getAllMonthlyAttendance(int year, int month) {

<<<<<<< HEAD
        List<Employee> employees = employeeRepository.findAllByIsActiveTrue();

        MonthlySummaryDto overall = MonthlySummaryDto.builder()
                .present(0)
                .absent(0)
                .leave(0)
                .halfDay(0)
                .late(0)
                .holidays(0)
                .weekends(0)
                .workingDays(0)
                .payableDays(0.0)
                .build();
=======
        List<Employee> employees = employeeRepository.findAll();

        MonthlySummaryDto overall = new MonthlySummaryDto(0, 0, 0, 0, 0);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        for (Employee emp : employees) {
            MonthlySummaryDto summary = calculateMonthlySummary(emp.getId(), year, month);

            overall.add(summary);
        }

        return overall;
    }

    @Override
    public List<AttendanceResponseDto> getTodayAttendance() {

        LocalDate today = LocalDate.now();

<<<<<<< HEAD
        List<Employee> employees = employeeRepository.findAllByIsActiveTrue()
=======
        List<Employee> employees = employeeRepository.findAll()
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                .stream()
                .filter(emp -> isEmployeeEligible(emp, LocalDate.now()))
                .toList();

        Map<UUID, Attendance> attendanceMap = attendanceRepository
                .findByDate(today)
                .stream()
                .collect(Collectors.toMap(
                        a -> a.getEmployee().getId(),
                        a -> a,
                        (a1, a2) -> a1));

        List<AttendanceResponseDto> result = new ArrayList<>();

        for (Employee emp : employees) {

            Attendance attendance = attendanceMap.get(emp.getId());

            String status;
            if (attendance != null) {

                status = attendance.getStatus() != null
                        ? attendance.getStatus().name()
                        : (attendance.getCheckInTime() != null
                                ? Attendance.AttendanceStatus.ONLINE.name()
                                : Attendance.AttendanceStatus.ABSENT.name());

                AttendanceResponseDto dto = DtoMapper.toDto(attendance);
                dto.setAttendanceStatus(status);
                result.add(dto);

            } else {
                // No attendance record
                boolean isHoliday = holidayRepository.existsByDate(today);
                DayOfWeek day = today.getDayOfWeek();

                if (isHoliday) {
                    status = Attendance.AttendanceStatus.HOLIDAY.name();
                } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                    status = Attendance.AttendanceStatus.WEEKEND.name();
                } else {
                    status = Attendance.AttendanceStatus.ABSENT.name();
                }

                result.add(AttendanceResponseDto.builder()
                        .employeeId(emp.getId())
                        .firstName(emp.getFirstName())
                        .lastName(emp.getLastName())
                        .employeeCode(emp.getEmployeeId())
                        .date(today)
                        .attendanceStatus(status)
                        .workedTime("00:00")
                        .build());
            }
        }

        return result;
    }

    @Override
    public List<AttendanceResponseDto> getAttendanceByDate(String date) {

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(date);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD");
        }

<<<<<<< HEAD
        List<Employee> employees = employeeRepository.findAllByIsActiveTrue()
=======
        List<Employee> employees = employeeRepository.findAll()
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                .stream()
                .filter(emp -> isEmployeeEligible(emp, parsedDate))
                .toList();

        Map<UUID, Attendance> attendanceMap = attendanceRepository
                .findByDate(parsedDate)
                .stream()
                .collect(Collectors.toMap(
                        a -> a.getEmployee().getId(),
                        a -> a,
                        (a1, a2) -> a1));

        boolean isHoliday = holidayRepository.existsByDate(parsedDate);
        DayOfWeek day = parsedDate.getDayOfWeek();

        List<AttendanceResponseDto> result = new ArrayList<>();

        for (Employee emp : employees) {

            Attendance attendance = attendanceMap.get(emp.getId());

            String status;
            if (attendance != null) {

                status = attendance.getStatus() != null
                        ? attendance.getStatus().name()
                        : (attendance.getCheckInTime() != null
                                ? Attendance.AttendanceStatus.ONLINE.name()
                                : Attendance.AttendanceStatus.ABSENT.name());

                AttendanceResponseDto dto = DtoMapper.toDto(attendance);
                dto.setAttendanceStatus(status);
                result.add(dto);

            } else {
                // No attendance record
                if (isHoliday) {
                    status = Attendance.AttendanceStatus.HOLIDAY.name();
                } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                    status = Attendance.AttendanceStatus.WEEKEND.name();
                } else {
                    status = Attendance.AttendanceStatus.ABSENT.name();
                }

                result.add(AttendanceResponseDto.builder()
                        .employeeId(emp.getId())
                        .firstName(emp.getFirstName())
                        .lastName(emp.getLastName())
                        .employeeCode(emp.getEmployeeId())
                        .date(parsedDate)
                        .attendanceStatus(status)
                        .workedTime("00:00")
                        .build());
            }
        }

        return result;
    }

    @Override
    public List<AttendanceResponseDto> getMyAttendanceByDate(
            Authentication authentication,
            LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Employee emp = user.getEmployee();

        if (!isEmployeeEligible(emp, date)) {
            return Collections.emptyList();
        }

        Optional<Attendance> attendanceOpt = attendanceRepository.findByEmployeeIdAndDate(emp.getId(), date);

        boolean isHoliday = holidayRepository.existsByDate(date);
        DayOfWeek day = date.getDayOfWeek();

        if (attendanceOpt.isPresent()) {

            Attendance attendance = attendanceOpt.get();

            String status = attendance.getStatus() != null
                    ? attendance.getStatus().name()
                    : (attendance.getCheckInTime() != null
                            ? Attendance.AttendanceStatus.ONLINE.name()
                            : Attendance.AttendanceStatus.ABSENT.name());

            AttendanceResponseDto dto = DtoMapper.toDto(attendance);
            dto.setAttendanceStatus(status);

            return List.of(dto);
        }

        // No attendance record → derive status
        String status;

        if (isHoliday) {
            status = Attendance.AttendanceStatus.HOLIDAY.name();
        } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            status = Attendance.AttendanceStatus.WEEKEND.name();
        } else {
            status = Attendance.AttendanceStatus.ABSENT.name();
        }

        return List.of(
                AttendanceResponseDto.builder()
                        .employeeId(emp.getId())
                        .firstName(emp.getFirstName())
                        .lastName(emp.getLastName())
                        .employeeCode(emp.getEmployeeId())
                        .date(date)
                        .attendanceStatus(status)
                        .workedTime("00:00")
                        .build());
    }

    @Override
    public WeeklyAdminResponseDto getWeeklyAttendance(UUID employeeId, LocalDate weekStart) {

        LocalDate weekEnd = weekStart.plusDays(6);
        User currentUser = getLoggedInUser();
        boolean isAdminOrHr = isAdminOrHr(currentUser);

        if (!isAdminOrHr) {
            UUID empId = currentUser.getEmployee().getId();

            WeeklySummaryDto summary = calculateWeeklySummary(empId, weekStart, weekEnd);

            return WeeklyAdminResponseDto.builder()
                    .employees(List.of(
                            WeeklyEmployeeSummaryDto.builder()
                                    .employeeId(empId)
                                    .employeeName(
                                            currentUser.getEmployee().getFirstName() + " " +
                                                    currentUser.getEmployee().getLastName())
                                    .summary(summary)
                                    .build()))
                    .overallSummary(summary)
                    .build();
        }

<<<<<<< HEAD
        List<Employee> employees = employeeRepository.findAllByIsActiveTrue()
=======
        List<Employee> employees = employeeRepository.findAll()
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                .stream()
                .filter(emp -> isEmployeeEligible(emp, weekStart))
                .toList();

        List<WeeklyEmployeeSummaryDto> employeeSummaries = new ArrayList<>();
        WeeklySummaryDto overall = new WeeklySummaryDto();

        for (Employee emp : employees) {
            WeeklySummaryDto summary = calculateWeeklySummary(emp.getId(), weekStart, weekEnd);

            employeeSummaries.add(
                    WeeklyEmployeeSummaryDto.builder()
                            .employeeId(emp.getId())
                            .employeeName(emp.getFirstName() + " " + emp.getLastName())
                            .summary(summary)
                            .build());

            overall.add(summary);
        }

        return WeeklyAdminResponseDto.builder()
                .employees(employeeSummaries)
                .overallSummary(overall)
                .build();
    }

    @Override
    public List<WeeklyTimelineDto> getWeeklyTimeline(
            Authentication auth,
            UUID employeeId,
            LocalDate weekStart) {

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDate start = weekStart;
        LocalDate end = weekStart.plusDays(6);

        List<Employee> employees;

        if (user.getRole() == User.Role.ROLE_EMPLOYEE) {
            employees = List.of(user.getEmployee());
        } else {
            employees = employeeId != null
                    ? List.of(employeeRepository.findById(employeeId)
                            .orElseThrow(() -> new ResourceNotFoundException("Employee not found")))
<<<<<<< HEAD
                    : employeeRepository.findAllByIsActiveTrue();
=======
                    : employeeRepository.findAll();
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        }

        List<WeeklyTimelineDto> result = new ArrayList<>();

        for (Employee emp : employees) {

            Map<LocalDate, Attendance> attendanceMap = attendanceRepository
                    .findWeeklyAttendance(emp.getId(), start, end)
                    .stream()
                    .collect(Collectors.toMap(
                            Attendance::getDate,
                            a -> a,
                            (a1, a2) -> a1));

            Set<LocalDate> holidayDates = holidayRepository.findHolidayDatesBetween(start, end);

            for (int i = 0; i < 7; i++) {
                LocalDate date = start.plusDays(i);
                DayOfWeek day = date.getDayOfWeek();

                Attendance a = attendanceMap.get(date);

                boolean isHoliday = holidayDates.contains(date);

                String status;

<<<<<<< HEAD
                if (a != null && a.getStatus() != null) {
                    status = a.getStatus().name();
=======
                if (a != null) {

                    status = a.getStatus() != null
                            ? a.getStatus().name()
                            : (a.getCheckInTime() != null
                                    ? Attendance.AttendanceStatus.ONLINE.name()
                                    : Attendance.AttendanceStatus.ABSENT.name());
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                } else if (isHoliday) {
                    status = Attendance.AttendanceStatus.HOLIDAY.name();
                } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                    status = Attendance.AttendanceStatus.WEEKEND.name();
                } else {
                    status = Attendance.AttendanceStatus.ABSENT.name();
                }

                if (a != null) {
                    result.add(mapToTimelineDto(a));
                } else {
                    result.add(new WeeklyTimelineDto(
                            emp.getId(),
                            emp.getFirstName(),
                            emp.getLastName(),
                            emp.getEmployeeId(),
                            date,
                            null,
                            null,
                            status,
                            0,
                            0,
                            false,
                            null,
                            emp.getIsActive()));
                }
            }
        }

        return result;
    }

    @Override
    public WeeklyAdminResponseDto getAllWeeklySummary(LocalDate weekStart) {

<<<<<<< HEAD
        List<Employee> employees = employeeRepository.findAllByIsActiveTrue();
=======
        List<Employee> employees = employeeRepository.findAll();
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        WeeklySummaryDto overall = new WeeklySummaryDto();
        List<WeeklyEmployeeSummaryDto> list = new ArrayList<>();

        for (Employee emp : employees) {
            if (!isEmployeeEligible(emp, weekStart)) {
                continue;
            }
            WeeklySummaryDto summary = calculateWeeklySummary(emp.getId(), weekStart, weekStart.plusDays(6));

            list.add(new WeeklyEmployeeSummaryDto(
                    emp.getId(),
                    emp.getFirstName() + " " + emp.getLastName(),
                    summary));

            overall.add(summary);
        }

        return new WeeklyAdminResponseDto(list, overall);
    }

    @Override
    public List<WeeklyTimelineDto> getMyTimeline(Authentication auth, LocalDate weekStart) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return attendanceRepository
                .findWeeklyAttendance(user.getEmployee().getId(),
                        weekStart, weekStart.plusDays(6))
                .stream()
                .map(this::mapToTimelineDto)
                .toList();
    }

    @Override
    public List<WeeklyTimelineDto> getAllTimelines(LocalDate weekStart, UUID employeeId) {

        LocalDate end = weekStart.plusDays(6);

        if (employeeId != null) {
            return attendanceRepository.findWeeklyAttendance(employeeId, weekStart, end)
                    .stream().map(this::mapToTimelineDto).toList();
        }

<<<<<<< HEAD
        return employeeRepository.findAllByIsActiveTrue().stream()
=======
        return employeeRepository.findAll().stream()
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                .flatMap(emp -> attendanceRepository.findWeeklyAttendance(emp.getId(), weekStart, end).stream())
                .map(this::mapToTimelineDto)
                .toList();
    }

    @Override
    public WeeklySummaryDto getMyWeeklySummary(Authentication auth, LocalDate weekStart) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UUID empId = user.getEmployee().getId();
        return calculateWeeklySummary(empId, weekStart, weekStart.plusDays(6));
    }

    @Override
    public WeeklySummaryDto getEmployeeWeeklySummary(UUID employeeId, LocalDate weekStart) {

        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        return calculateWeeklySummary(
                employeeId,
                weekStart,
                weekStart.plusDays(6));
    }

<<<<<<< HEAD

    @Override
    public AttendanceResponseDto forceCheckout(UUID employeeId) {

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndDate(employeeId, LocalDate.now())
                .orElseThrow(() -> new ResourceNotFoundException("No check-in record found for today"));

        Employee emp = attendance.getEmployee();

        if (!emp.getIsActive()) {
            throw new InactiveEmployeeException("Inactive employee cannot be checked out");
        }

        // If already checked out, just return
        if (attendance.getCheckOutTime() != null) {
            return DtoMapper.toDto(attendance);
        }

        // Force checkout at current time
        attendance.setCheckOutTime(Instant.now());
        calculateFinalAttendance(attendance);
        attendanceRepository.save(attendance);
        auditLogService.log("FORCE_CHECK_OUT", "ATTENDANCE", buildAttendanceAuditDetails("was force checked out", attendance));

        sendNotification(emp, "Force Check-Out Recorded");

        return DtoMapper.toDto(attendance);
    }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @Override
    public void autoCheckoutEndOfDay() {
        LocalDate today = LocalDate.now();

        // Get all check-ins without checkout
        List<Attendance> records = attendanceRepository.findByDateAndCheckedInWithoutCheckout(today);

<<<<<<< HEAD
        for (Attendance attendance : records) {
            attendance.setCheckOutTime(Instant.now());
=======
        Instant autoCheckoutTime = LocalDateTime
                .of(today, LocalTime.of(23, 59))
                .atZone(ZoneId.systemDefault())
                .toInstant();

        for (Attendance attendance : records) {
            attendance.setCheckOutTime(autoCheckoutTime);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

            Employee emp = attendance.getEmployee();

            if (!emp.getIsActive()) {
                continue;
            }

            calculateFinalAttendance(attendance);

<<<<<<< HEAD
            if (attendance.getStatus() == null
                    || attendance.getStatus() == Attendance.AttendanceStatus.ONLINE) {
=======
            if (attendance.getStatus() == null) {
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                long workedMinutes = attendance.getTotalMinutes() != null ? attendance.getTotalMinutes() : 0;
                attendance.setStatus(workedMinutes < 240
                        ? Attendance.AttendanceStatus.HALF_DAY
                        : Attendance.AttendanceStatus.PRESENT);
            }

            attendanceRepository.save(attendance);
<<<<<<< HEAD
            auditLogService.log("AUTO_CHECK_OUT", "ATTENDANCE", buildAttendanceAuditDetails("was auto checked out", attendance));
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        }

        log.info("Auto checkout completed for {} records at end of day", records.size());
    }

<<<<<<< HEAD
    @Override
    public void notifyPendingCheckoutEmployees() {

        LocalDate today = LocalDate.now();

        List<Attendance> onlineEmployees = attendanceRepository.findByDateAndStatus(today, Attendance.AttendanceStatus.ONLINE);

        for(Attendance attendance : onlineEmployees) {
            Employee emp = attendance.getEmployee();
            if(!emp.getIsActive()) continue;
            if (attendance.getCheckOutTime() != null) continue;

            String message = "You are still checked in. Please checkout.";


            try {
                notificationService.sendNotification(
                        NotificationRequestDto.builder()
                                .type("ATTENDANCE_REMINDER")
                                .date(today)
                                .title("Checkout Reminder")
                                .message(message)
                                .senderId(emp.getId())
                                .receiverId(emp.getId())
                                .clickAction("/attendance")
                                .build());

                notificationService.sendNotification(
                        NotificationRequestDto.builder()
                                .type("ATTENDANCE_ALERT")
                                .date(today)
                                .title("Employee Not Checked Out")
                                .message(emp.getFirstName() + " " + emp.getLastName() + " is still online")
                                .senderId(emp.getId())
                                .targetRole("ROLE_ADMIN") // Admin
                                .clickAction("/attendance")
                                .build());

                notificationService.sendNotification(
                        NotificationRequestDto.builder()
                                .type("ATTENDANCE_ALERT")
                                .date(today)
                                .title("Employee Not Checked Out")
                                .message(emp.getFirstName() + " " + emp.getLastName() + " is still online")
                                .senderId(emp.getId())
                                .targetRole("ROLE_HR") // HR
                                .clickAction("/attendance")
                                .build());
            }catch (Exception e) {
                log.error("Failed to send checkout reminder for {}", emp.getId(), e);
            }
        }

        log.info("Checkout reminder sent to {} employees", onlineEmployees.size());

    }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    private WeeklySummaryDto calculateWeeklySummary(UUID employeeId, LocalDate start, LocalDate end) {

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (!isEmployeeEligible(emp, start)) {
<<<<<<< HEAD
            return WeeklySummaryDto.builder()
                    .present(0)
                    .absent(0)
                    .leave(0)
                    .halfDay(0)
                    .late(0)
                    .holidays(0)
                    .weekends(0)
                    .workingDays(0)
                    .payableDays(0.0)
                    .build();
        }

        List<Attendance> records = attendanceRepository.findByEmployee_IdAndDateBetween(employeeId, start, end);

        Map<LocalDate, Attendance> attendanceMap = records.stream()
                .collect(Collectors.toMap(
                        Attendance::getDate,
                        a -> a,
                        (a1, a2) -> a1));

        Set<LocalDate> holidayDates = holidayRepository.findHolidayDatesBetween(start, end);

        int present = 0;
        int absent = 0;
        int leave = 0;
        int halfDay = 0;
        int late = 0;
        int holidays = 0;
        int weekends = 0;
        int workingDays = 0;

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            if (emp.getResignationDate() != null &&
                    date.isAfter(emp.getResignationDate()))
                continue;

            DayOfWeek day = date.getDayOfWeek();
            boolean isHoliday = holidayDates.contains(date);

            if (isHoliday) {
                holidays++;
=======
            return new WeeklySummaryDto(0, 0, 0, 0, 0);
        }

        List<Attendance> records = attendanceRepository.findWeeklyAttendance(employeeId, start, end);

        int present = 0, halfDay = 0, leave = 0, weekend = 0, holiday = 0;

        Map<LocalDate, Attendance> map = records.stream().collect(Collectors.toMap(
                Attendance::getDate,
                a -> a,
                (a1, a2) -> a1));
        Set<LocalDate> holidayDates = holidayRepository.findHolidayDatesBetween(start, end);

        for (int i = 0; i < 7; i++) {
            LocalDate date = start.plusDays(i);
            DayOfWeek day = date.getDayOfWeek();
            boolean isHoliday = holidayDates.contains(date);

            if (emp.getResignationDate() != null &&
                    date.isAfter(emp.getResignationDate())) {
                continue;
            }

            if (isHoliday) {
                holiday++;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                continue;
            }

            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
<<<<<<< HEAD
                weekends++;
                continue;
            }

            workingDays++;

            Attendance attendance = attendanceMap.get(date);

            if (attendance == null) {
                absent++;
                continue;
            }

            Attendance.AttendanceStatus status = attendance.getStatus();

            if (status == null) {
                absent++;
                continue;
            }

            switch (status) {
                case PRESENT:
                case ONLINE:
                    present++;
                    break;

                case HALF_DAY:
                    halfDay++;
                    break;

                case ON_LEAVE:
                    leave++;
                    break;

                default:
                    absent++;
                    break;
            }

            if (Boolean.TRUE.equals(attendance.getLate())) {
                late++;
            }
        }

        double payableDays = present
                + leave
                + holidays
                + (halfDay * 0.5);

        return WeeklySummaryDto.builder()
                .present(present)
                .absent(absent)
                .leave(leave)
                .halfDay(halfDay)
                .late(late)
                .holidays(holidays)
                .weekends(weekends)
                .workingDays(workingDays)
                .payableDays(payableDays)
                .build();
=======
                weekend++;
                continue;
            }

            Attendance a = map.get(date);
            if (a == null) {
                leave++;
            } else if (a.getCheckInTime() != null && a.getStatus() == null) {
                a.setStatus(Attendance.AttendanceStatus.ONLINE);
                present++;
            } else {
                switch (a.getStatus()) {
                    case PRESENT:
                        present++;
                        break;
                    case HALF_DAY:
                        halfDay++;
                        break;
                    case ON_LEAVE:
                        leave++;
                        break;
                    case ONLINE:
                        present++;
                        break;
                    case LATE:
                        present++;
                        break;
                    case HOLIDAY:
                        holiday++;
                        break;
                }
            }

        }

        return new WeeklySummaryDto(
                present,
                halfDay,
                leave,
                weekend,
                present + halfDay);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }

    private MonthlySummaryDto calculateMonthlySummary(UUID employeeId, int year, int month) {

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
<<<<<<< HEAD
        LocalDate today = LocalDate.now();
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (!emp.getIsActive()) {
<<<<<<< HEAD
            return MonthlySummaryDto.builder()
                    .present(0)
                    .absent(0)
                    .leave(0)
                    .halfDay(0)
                    .late(0)
                    .holidays(0)
                    .weekends(0)
                    .workingDays(0)
                    .payableDays(0.0)
                    .build();
        }

        List<Attendance> records = attendanceRepository.findByEmployee_IdAndDateBetween(employeeId, start, end);

        Map<LocalDate, Attendance> attendanceMap = records.stream()
                .collect(Collectors.toMap(
                        Attendance::getDate,
                        a -> a,
                        (a1, a2) -> a1));

        Set<LocalDate> holidayDates = holidayRepository.findHolidayDatesBetween(start, end);

        int present = 0;
        int absent = 0;
        int leave = 0;
        int halfDay = 0;
        int late = 0;
        int holidays = 0;
        int weekends = 0;
        int workingDays = 0;

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            if (date.isAfter(today))
                continue;

            if (emp.getResignationDate() != null &&
                    date.isAfter(emp.getResignationDate()))
                continue;

            DayOfWeek day = date.getDayOfWeek();
            boolean isHoliday = holidayDates.contains(date);

            if (isHoliday) {
                holidays++;
=======
            return new MonthlySummaryDto(0, 0, 0, 0, 0);
        }

        List<Attendance> records = attendanceRepository.findWeeklyAttendance(employeeId, start, end);

        int present = 0, halfDay = 0, leave = 0, weekend = 0, holiday = 0;

        Map<LocalDate, Attendance> map = records.stream().collect(Collectors.toMap(
                Attendance::getDate,
                a -> a,
                (a1, a2) -> a1));
        Set<LocalDate> holidayDates = holidayRepository.findHolidayDatesBetween(start, end);

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            DayOfWeek day = date.getDayOfWeek();
            boolean isHoliday = holidayDates.contains(date);

            if (emp.getResignationDate() != null &&
                    date.isAfter(emp.getResignationDate())) {
                continue;
            }

            if (isHoliday) {
                holiday++;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                continue;
            }

            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
<<<<<<< HEAD
                weekends++;
                continue;
            }

            workingDays++;

            Attendance attendance = attendanceMap.get(date);

            if (attendance == null) {
                absent++;
                continue;
            }

            Attendance.AttendanceStatus status = attendance.getStatus();

            if (status == null) {
                absent++;
                continue;
            }

            switch (status) {
                case PRESENT:
                case ONLINE:
                    present++;
                    break;

                case HALF_DAY:
                    halfDay++;
                    break;

                case ON_LEAVE:
                    leave++;
                    break;

                default:
                    absent++;
                    break;
            }

            if (Boolean.TRUE.equals(attendance.getLate())) {
                late++;
            }
        }

        double payableDays = present
                + leave
                + holidays
                + (halfDay * 0.5);

        return MonthlySummaryDto.builder()
                .present(present)
                .absent(absent)
                .leave(leave)
                .halfDay(halfDay)
                .late(late)
                .holidays(holidays)
                .weekends(weekends)
                .workingDays(workingDays)
                .payableDays(payableDays)
                .build();
=======
                weekend++;
                continue;
            }

            Attendance a = map.get(date);
            if (a == null) {
                leave++;
            } else if (a.getCheckInTime() != null && a.getStatus() == null) {

                a.setStatus(Attendance.AttendanceStatus.ONLINE);
                present++;
            } else {
                switch (a.getStatus()) {
                    case PRESENT:
                        present++;
                        break;
                    case HALF_DAY:
                        halfDay++;
                        break;
                    case ON_LEAVE:
                        leave++;
                        break;
                    case ONLINE:
                        present++;
                        break;
                    case LATE:
                        present++;
                        break;
                    case HOLIDAY:
                        holiday++;
                        break;
                }
            }

        }

        return new MonthlySummaryDto(
                present,
                halfDay,
                leave,
                weekend,
                present + halfDay);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    }

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private boolean isAdminOrHr(User user) {
        return user.getRole() == User.Role.ROLE_ADMIN ||
                user.getRole() == User.Role.ROLE_HR;
    }

    private WeeklyTimelineDto mapToTimelineDto(Attendance a) {

        Employee emp = a.getEmployee();

        String checkIn = a.getCheckInTime() != null
                ? a.getCheckInTime()
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                        .toString()
                : null;

        String checkOut = a.getCheckOutTime() != null
                ? a.getCheckOutTime()
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                        .toString()
                : null;

        return new WeeklyTimelineDto(
                emp.getId(),
                emp.getFirstName(),
                emp.getLastName(),
                emp.getEmployeeId(),
                a.getDate(),
                checkIn,
                checkOut,
<<<<<<< HEAD
                a.getStatus() != null
                        ? a.getStatus().name()
                        : Attendance.AttendanceStatus.ABSENT.name(),
=======
                a.getStatus().name(),
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                a.getTotalMinutes() != null ? a.getTotalMinutes().intValue() : 0,
                a.getOvertimeMinutes() != null ? a.getOvertimeMinutes().intValue() : 0,
                isLate(a),
                a.getWorkMode() != null ? a.getWorkMode().name() : null,
                emp.getIsActive());
    }

    private boolean isEmployeeEligible(Employee emp, LocalDate date) {
        if (!emp.getIsActive())
            return false;

        if (emp.getResignationDate() != null &&
                date.isAfter(emp.getResignationDate())) {
            return false;
        }
        return true;
    }

<<<<<<< HEAD
    private String buildAttendanceAuditDetails(String action, Attendance attendance) {
        return buildAttendanceAuditDetails(
                action,
                attendance,
                attendance.getLatitude(),
                attendance.getLongitude(),
                attendance.getLocationName());
    }

    private String buildAttendanceAuditDetails(
            String action,
            Attendance attendance,
            Double latitude,
            Double longitude,
            String locationName) {

        Employee employee = attendance.getEmployee();
        String employeeCode = employee.getEmployeeId() != null ? employee.getEmployeeId() : "N/A";
        String employeeName = employee.getFirstName() + " " + employee.getLastName();
        String location = locationName != null && !locationName.isBlank() ? locationName : attendance.getLocationName();
        String coordinates = latitude != null && longitude != null ? latitude + "," + longitude : null;

        StringBuilder details = new StringBuilder();
        details.append("Employee code ")
                .append(employeeCode)
                .append(" (")
                .append(employeeName)
                .append(") ")
                .append(action)
                .append(" on ")
                .append(attendance.getDate());

        if (location != null && !location.isBlank()) {
            details.append(" from ").append(location);
        }

        if (coordinates != null) {
            details.append(" [").append(coordinates).append("]");
        }

        return details.toString();
    }


    @Override
    public List<EmployeeTodayDto> getAllEmployeesTodayStatus() {

        LocalDate today = LocalDate.now();

        List<Employee> employees = employeeRepository.findAllByIsActiveTrue()
                .stream()
                .filter(emp -> isEmployeeEligible(emp, today))
                .toList();

        Map<UUID, Attendance> attendanceMap = attendanceRepository
                .findByDate(today)
                .stream()
                .collect(Collectors.toMap(
                        a -> a.getEmployee().getId(),
                        a -> a,
                        (a1, a2) -> a1));

        boolean isHoliday = holidayRepository.existsByDate(today);
        DayOfWeek day = today.getDayOfWeek();

        List<EmployeeTodayDto> result = new ArrayList<>();

        for (Employee emp : employees) {

            Attendance attendance = attendanceMap.get(emp.getId());

            String status;
            String checkIn = null;
            String checkOut = null;

            if (attendance != null) {

                status = attendance.getStatus() != null
                        ? attendance.getStatus().name()
                        : (attendance.getCheckInTime() != null
                        ? Attendance.AttendanceStatus.ONLINE.name()
                        : Attendance.AttendanceStatus.ABSENT.name());

                checkIn = attendance.getCheckInTime() != null
                        ? attendance.getCheckInTime()
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                        .toString()
                        : null;

                checkOut = attendance.getCheckOutTime() != null
                        ? attendance.getCheckOutTime()
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                        .toString()
                        : null;

            } else {

                if (isHoliday) {
                    status = Attendance.AttendanceStatus.HOLIDAY.name();
                } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                    status = Attendance.AttendanceStatus.WEEKEND.name();
                } else {
                    status = Attendance.AttendanceStatus.ABSENT.name();
                }
            }

            result.add(EmployeeTodayDto.builder()
                    .employeeId(emp.getEmployeeId())
                    .firstName(emp.getFirstName())
                    .lastName(emp.getLastName())
                    .profileImage(emp.getAvatar())
                    .date(today)
                    .status(status)
                    .checkInTime(checkIn)
                    .checkOutTime(checkOut)
                    .build());
        }

        return result;
    }


    @Override
    public AttendanceResponseDto updateAttendance(UpdateAttendanceRequest request) {

        if (request.getEmployeeId() == null || request.getDate() == null) {
            throw new IllegalArgumentException("EmployeeId and Date are required");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndDate(request.getEmployeeId(), request.getDate())
                .orElseGet(() -> {
                    Attendance newAttendance = new Attendance();
                    newAttendance.setEmployee(employee);
                    newAttendance.setDate(request.getDate());
                    return newAttendance;
                });

        ZoneId zone = ZoneId.systemDefault();
        String previousCheckIn = formatAttendanceTime(attendance.getCheckInTime(), zone);
        String previousCheckOut = formatAttendanceTime(attendance.getCheckOutTime(), zone);
        String previousStatus = attendance.getStatus() != null ? attendance.getStatus().name() : "N/A";

        attendance.setCheckInTime(request.getCheckInTime() != null
                ? request.getCheckInTime()
                .atDate(request.getDate())
                .atZone(zone)
                .toInstant()
                : null);

        attendance.setCheckOutTime(request.getCheckOutTime() != null
                ? request.getCheckOutTime()
                .atDate(request.getDate())
                .atZone(zone)
                .toInstant()
                : null);

        // If both present → recalculate
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            calculateFinalAttendance(attendance);
        } else {
            attendance.setTotalMinutes(0L);
            attendance.setBreakMinutes(0L);
            attendance.setOvertimeMinutes(0L);
            attendance.setWorkedTime(null);
        }

        // Manual Status Override
        if (request.getStatus() != null) {
            try {
                attendance.setStatus(
                        Attendance.AttendanceStatus.valueOf(request.getStatus().toUpperCase()));
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid status value");
            }
        }

        if (request.getStatus() == null && request.getCheckInTime() != null) {

            LocalTime checkIn = request.getCheckInTime();

            if (checkIn.isAfter(OFFICE_START_TIME)) {
                attendance.setLate(true);
            } else {
                attendance.setLate(false);
            }
        }

        attendanceRepository.save(attendance);
        auditLogService.log("UPDATE", "ATTENDANCE", buildAttendanceUpdateAuditDetails(
                attendance,
                previousStatus,
                previousCheckIn,
                previousCheckOut,
                zone));

        sendNotification(employee, "Attendance Updated");

        return DtoMapper.toDto(attendance);
    }

    private String buildAttendanceUpdateAuditDetails(
            Attendance attendance,
            String previousStatus,
            String previousCheckIn,
            String previousCheckOut,
            ZoneId zone) {

        Employee employee = attendance.getEmployee();
        String employeeCode = employee.getEmployeeId() != null ? employee.getEmployeeId() : "N/A";
        String employeeName = employee.getFirstName() + " " + employee.getLastName();
        String currentStatus = attendance.getStatus() != null ? attendance.getStatus().name() : "N/A";
        String currentCheckIn = formatAttendanceTime(attendance.getCheckInTime(), zone);
        String currentCheckOut = formatAttendanceTime(attendance.getCheckOutTime(), zone);

        return "Updated attendance for employee code " + employeeCode + " (" + employeeName + ") on "
                + attendance.getDate()
                + ": status " + previousStatus + " -> " + currentStatus
                + ", check-in " + previousCheckIn + " -> " + currentCheckIn
                + ", check-out " + previousCheckOut + " -> " + currentCheckOut;
    }

    private String formatAttendanceTime(Instant instant, ZoneId zone) {
        if (instant == null) {
            return "N/A";
        }

        return instant.atZone(zone).toLocalTime().toString();
    }

    @Override
    public void deleteAttendance(UUID employeeId, LocalDate date) {

        if (employeeId == null || date == null) {
            throw new IllegalArgumentException("EmployeeId and Date are required");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndDate(employeeId, date)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found"));

        attendanceRepository.delete(attendance);

        sendNotification(employee, "Attendance Deleted");
    }



    @Override
    @Transactional
    public void addEmployeeMonthlyAttendance(MonthlyAttendanceRequest request) {

        if (request.getEmployeeId() == null) {
            throw new IllegalArgumentException("EmployeeId is required");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        ZoneId zone = ZoneId.systemDefault();

        for (MonthlyAttendanceRequest.DailyAttendanceDto dto : request.getRecords()) {

            if (dto.getDate() == null) continue;

            Attendance attendance = attendanceRepository
                    .findByEmployeeIdAndDate(request.getEmployeeId(), dto.getDate())
                    .orElseGet(() -> {
                        Attendance a = new Attendance();
                        a.setEmployee(employee);
                        a.setDate(dto.getDate());
                        return a;
                    });

//            attendance.setEmployee(employee);
            attendance.setDate(dto.getDate());

            if (dto.getCheckIn() != null) {
                attendance.setCheckInTime(
                        dto.getCheckIn().atDate(dto.getDate()).atZone(zone).toInstant());
            }
 
            if (dto.getCheckOut() != null) {
                attendance.setCheckOutTime(
                        dto.getCheckOut().atDate(dto.getDate()).atZone(zone).toInstant());
            }
 
            // Save here to ensure entity is managed before calculateFinalAttendance (which performs DB queries)
            attendance = attendanceRepository.save(attendance);
 
            if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
                calculateFinalAttendance(attendance);
            }
 
            if (dto.getStatus() != null) {
                attendance.setStatus(
                        Attendance.AttendanceStatus.valueOf(dto.getStatus().toUpperCase()));
            }
 
            attendance.setLate(dto.getCheckIn() != null &&
                    dto.getCheckIn().isAfter(OFFICE_START_TIME));
 
            // Second save to capture status and late updates
            attendance = attendanceRepository.save(attendance);
 
 
            if (dto.getBreakStart() != null && dto.getBreakEnd() != null) {
                final Attendance finalAttendance = attendance;
                AttendanceBreak b = breakRepository.findByAttendance(attendance)
                        .orElseGet(() -> {
                            AttendanceBreak newBreak = new AttendanceBreak();
                            newBreak.setAttendance(finalAttendance);
                            return newBreak;
                        });
 
                b.setBreakStart(
                        dto.getBreakStart().atDate(dto.getDate()).atZone(zone).toInstant()
                );
                b.setBreakEnd(
                        dto.getBreakEnd().atDate(dto.getDate()).atZone(zone).toInstant()
                );
                b.setType(dto.getBreakType());
                breakRepository.save(b);
            }


        }

        sendNotification(employee, "Monthly Attendance Added");
    }
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
