package com.hrms.hrm.service.impl;

<<<<<<< HEAD
import com.hrms.hrm.dto.*;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.*;
import com.hrms.hrm.model.Leave.LeaveStatus;
import com.hrms.hrm.model.Leave.LeaveType;
import com.hrms.hrm.repository.*;
import com.hrms.hrm.service.FcmService;
import com.hrms.hrm.service.LeaveEmailService;
=======
import com.hrms.hrm.dto.LeaveActionRequestDto;
import com.hrms.hrm.dto.LeaveRequestDto;
import com.hrms.hrm.dto.LeaveResponseDto;
import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.Leave;
import com.hrms.hrm.model.Leave.LeaveStatus;
import com.hrms.hrm.model.Leave.LeaveType;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.LeaveRepository;
import com.hrms.hrm.repository.UserRepository;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.service.LeaveService;
import com.hrms.hrm.service.NotificationService;
import com.hrms.hrm.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Sort;
<<<<<<< HEAD
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
=======
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveServiceImpl implements LeaveService {

<<<<<<< HEAD
        private final LeaveRepository leaveRepository;
        private final NotificationService notificationService;
        private final EmployeeRepository employeeRepository;
        private final UserRepository userRepository;
        private final AttendanceRepository attendanceRepository;
        private final HolidayRepository holidayRepository;
        private final LeaveEmailService leaveEmailService;
        private final FcmService fcmService;


        private static final int MAX_CASUAL_LEAVES = 6;
        private static final int MAX_SICK_LEAVES = 4;
        private static final int MAX_MANAGER_COMMENT_LENGTH = 500;

        private static final double CASUAL_PER_MONTH = 6.0 / 12;

        @Override
        public LeaveResponseDto applyLeave(LeaveRequestDto request) {
                validateLeaveRequest(request);
                if (request.getEmployeeId() == null) {
                        throw new IllegalArgumentException("Employee id is required");
                }

                Employee employee = employeeRepository.findById(request.getEmployeeId())
                                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

                validateAttendanceConflict(
                        employee.getId(),
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getHalfDayType(),
                        false
                );

                if (request.getHalfDayType() != null && !request.getHalfDayType().isBlank()) {

                        Attendance attendance = attendanceRepository
                                .findByEmployeeIdAndDate(employee.getId(), request.getStartDate())
                                .orElse(null);

                        if ("AFTERNOON".equalsIgnoreCase(request.getHalfDayType())) {

                                if (attendance == null || attendance.getCheckInTime() == null) {
                                        throw new IllegalStateException("Check-in required for afternoon half-day leave");
                                }

                        }

                }


                LeaveType leaveType = parseLeaveType(request.getLeaveType());

                if (leaveType == LeaveType.CASUAL) {

                        if (request.getHalfDayType() == null) {
                                // Full day → must be prior
                                if (!request.getStartDate().isAfter(LocalDate.now())) {
                                        throw new IllegalArgumentException("Casual leave must be applied in advance");
                                }
                        }

                }

                Leave leave = Leave.builder()
                                .employee(employee)
                                .startDate(request.getStartDate())
                                .endDate(request.getEndDate())
                                .leaveType(leaveType)
                                .reason(request.getReason())
                                .status(LeaveStatus.PENDING)
                                .appliedOn(LocalDate.now())
                                .build();

//                int days = calculateWorkingDays(request.getStartDate(), request.getEndDate());

//                int days;
//
//                if (Boolean.TRUE.equals(request.getHalfDay())) {
//
//                        if (!request.getStartDate().isEqual(request.getEndDate())) {
//                                throw new IllegalArgumentException("Half day leave must be for a single day");
//                        }
//
//                        days = 1;
//                        leave.setHalfDay(true);
//
//                } else {
//
//                        days = calculateWorkingDays(request.getStartDate(), request.getEndDate());
//                        leave.setHalfDay(false);
//                }
//
//                leave.setDays(days);



                if (request.getHalfDayType() != null && !request.getHalfDayType().isBlank()) {

                        if (!request.getStartDate().isEqual(request.getEndDate())) {
                                throw new IllegalArgumentException("Half day leave must be single day");
                        }

                        LocalDate date = request.getStartDate();

                        boolean isWeekend =
                                date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                                        date.getDayOfWeek() == DayOfWeek.SUNDAY;

                        if (isWeekend) {
                                throw new IllegalArgumentException("Cannot apply half day leave on weekends");
                        }

                        if (holidayRepository.existsByDate(date)) {
                                throw new IllegalArgumentException("Cannot apply half day leave on holidays");
                        }

                        try {
                                leave.setHalfDayType(Leave.HalfDayType.valueOf(request.getHalfDayType().toUpperCase()));
                        } catch (Exception e) {
                                throw new IllegalArgumentException("Invalid half day type");
                        }

                        leave.setDays(0.5);

                } else {

                        int days = calculateWorkingDays(request.getStartDate(), request.getEndDate());
                        leave.setDays(days);
                }

                boolean overlap = leaveRepository.existsByEmployeeIdAndDateRange(
                        employee.getId(),
                        request.getStartDate(),
                        request.getEndDate()
                );

                if (overlap) {
                        throw new IllegalArgumentException("Leave already exists for selected date");
                }

                Leave savedLeave = leaveRepository.save(leave);
                log.info("Leave applied - Employee: {} | Period: {} to {}",
                                employee.getId(), request.getStartDate(), request.getEndDate());

//                List<User>  hrs = userRepository.findByRole(User.Role.ROLE_HR);
//
//                hrs.forEach(hr -> {
//
//                        leaveEmailService.sendLeaveEmail(
//                                hr.getEmail(),
//                                savedLeave,
//                                employee.getFirstName() + " " + employee.getLastName(),
//                                "APPLIED"
//                        );
//                });

                String hrEmail = "hr@raynxsystems.in";
//                String hrEmail = "vinodmudavath30@gmail.com";

                leaveEmailService.sendLeaveEmail(
                        hrEmail,
                        savedLeave,
                        employee.getFirstName() + " " + employee.getLastName(),
                        "APPLIED"
                );

                List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);
                admins.forEach(admin -> {
                        try {
                                if (admin.getEmployee() == null) {
                                        log.warn("Admin {} has no employee mapping, skipping notification",
                                                        admin.getId());
                                        return;
                                }

                                NotificationRequestDto notification = NotificationRequestDto.builder()
                                                .type("INFO")
                                                .title("New Leave Request")
                                                .message(String.format("%s %s applied leave from %s to %s",
                                                                employee.getFirstName(), employee.getLastName(),
                                                                request.getStartDate(), request.getEndDate()))
                                                .date(LocalDate.now())
                                                .senderId(employee.getId())
                                                .receiverId(admin.getEmployee().getId())
                                                .targetRole("ROLE_ADMIN")
                                        .clickAction("/leaves")
                                                .build();

                                notificationService.sendNotification(notification);

                                if (admin.getFcmToken() != null) {
                                        fcmService.sendPushNotification(
                                                admin.getFcmToken(),
                                                "New Leave Request",
                                                String.format(
                                                        "%s %s applied for leave from %s to %s",
                                                        employee.getFirstName(),
                                                        employee.getLastName(),
                                                        request.getStartDate(),
                                                        request.getEndDate()
                                                ),
                                                "/leaves"
                                        );
                                }

                                log.debug("Notification sent to admin userId: {}", admin.getId());
                        } catch (Exception e) {
                                log.error("Failed to send leave notification to admin {}: {}", admin.getId(),
                                                e.getMessage(), e);
                        }
                });

                return DtoMapper.toDto(savedLeave);
        }

        @Transactional
        @Override
        public LeaveResponseDto actOnLeave(UUID leaveId, LeaveActionRequestDto actionRequest) {
                if (actionRequest == null) {
                        throw new IllegalArgumentException("Leave action request is required");
                }

                Leave leave = leaveRepository.findById(leaveId)
                                .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));


//                if (leave.getAppliedOn().plusDays(2).isBefore(LocalDate.now())) {
//                        throw new IllegalStateException("Approval link expired");
//                }

                // Prevent duplicate actions
                if (leave.getStatus() != LeaveStatus.PENDING) {
                        throw new IllegalStateException(
                                "Leave has already been " + leave.getStatus() + ". Action cannot be performed again."
                        );
                }


                User authenticatedUser = getAuthenticatedUserOrNull();
                LeaveActionActor actor = resolveLeaveActionActor(actionRequest, authenticatedUser);
                validateLeaveActionActor(actor);

                String action = normalizeLeaveAction(actionRequest.getAction());
                Leave unpaidLeave = null;

                if ("APPROVE".equals(action)
                        && isFullDayLeave(leave)
                        && hasAttendanceToOverwrite(leave)
                        && !Boolean.TRUE.equals(actionRequest.getOverrideAttendance())) {
                        throw new IllegalStateException(
                                "Check-in already present for this leave date. Confirm overwrite to approve leave."
                        );
                }

                UUID employeeId = leave.getEmployee().getId();
                int year = leave.getStartDate().getYear();
                double requestedDays = leave.getDays();

                switch (action) {
                        case "APPROVE" -> {


//                                if (LocalDate.now().isAfter(leave.getAppliedOn().plusDays(2))) {
//                                        throw new IllegalStateException("Approval time expired. Cannot approve.");
//                                }

//                                UUID employeeId = leave.getEmployee().getId();
//                                int year = leave.getStartDate().getYear();
//                                double requestedDays = leave.getDays();

                                if (leave.getLeaveType() == LeaveType.CASUAL) {

                                        double usedCL = getUsedLeaves(employeeId, LeaveType.CASUAL, year);
                                        double  accruedCL = calculateCasualAccruedLeaves();
                                        int carryForwardCL = getCarryForwardCasual(employeeId, year);

//                                        double  remainingCL = (accruedCL + carryForwardCL) - usedCL;

                                        double remainingCL = Math.max(accruedCL + carryForwardCL - usedCL, 0);
                                        if (remainingCL <= 0) {
                                                // No balance → full unpaid
                                                leave.setLeaveType(LeaveType.UNPAID);
                                        }

                                        else if (remainingCL < requestedDays && remainingCL > 0) {

                                                double unpaidDays = requestedDays - remainingCL;
                                                LocalDate originalEndDate = leave.getEndDate();

                                                // Handle paid portion
                                                if (remainingCL >= 1) {

                                                        LocalDate paidEndDate = leave.getStartDate()
                                                                .plusDays((long) remainingCL - 1);

                                                        leave.setEndDate(paidEndDate);
                                                        leave.setDays(remainingCL);

                                                        unpaidLeave = Leave.builder()
                                                                .employee(leave.getEmployee())
                                                                .startDate(paidEndDate.plusDays(1))
                                                                .endDate(originalEndDate)
                                                                .leaveType(LeaveType.UNPAID)
                                                                .days(unpaidDays)
                                                                .status(LeaveStatus.APPROVED)
                                                                .appliedOn(leave.getAppliedOn())
                                                                .reason("Auto-converted due to insufficient balance")
                                                                .build();

                                                } else {
                                                        // remainingCL = 0.5 case

                                                        leave.setEndDate(leave.getStartDate());
                                                        leave.setDays(remainingCL);


                                                        unpaidLeave = Leave.builder()
                                                                .employee(leave.getEmployee())
                                                                .startDate(leave.getStartDate().plusDays(1))
                                                                .endDate(originalEndDate)
                                                                .leaveType(LeaveType.UNPAID)
                                                                .days(unpaidDays)
                                                                .status(LeaveStatus.APPROVED)
                                                                .appliedOn(leave.getAppliedOn())
                                                                .reason("Auto-converted due to insufficient balance")
                                                                .build();
                                                }

                                                leaveRepository.save(unpaidLeave);
                                        }

                                } else if (leave.getLeaveType() == LeaveType.SICK) {

                                        double usedSL = getUsedLeaves(employeeId, LeaveType.SICK, year);
                                        double remainingSL = MAX_SICK_LEAVES - usedSL;

                                        if (requestedDays > remainingSL) {

                                                leave.setLeaveType(LeaveType.UNPAID);

                                                log.info("Sick leave exceeded. Converted to UNPAID leave. Employee: {}", employeeId);
                                                NotificationRequestDto notification = NotificationRequestDto.builder()
                                                        .type("ALERT")
                                                        .title("Leave Converted to Unpaid")
                                                        .message("Your sick leave exceeded the allowed limit and has been converted to UNPAID leave.")
                                                        .date(LocalDate.now())
                                                        .senderId(actor.employeeId())
                                                        .receiverId(leave.getEmployee().getId())
                                                        .targetRole("ROLE_EMPLOYEE")
                                                        .clickAction("/leaves")
                                                        .build();

                                                notificationService.sendNotification(notification);
                                        }
                                }

                                leave.setStatus(LeaveStatus.APPROVED);


                                if (unpaidLeave != null) {
                                        markAttendanceAsLeave(leave);
                                        markAttendanceAsLeave(unpaidLeave);
                                        notificationService.sendNotification(
                                                NotificationRequestDto.builder()
                                                        .type("ALERT")
                                                        .title("Partial Leave Converted")
                                                        .message("Part of your leave has been converted to UNPAID due to insufficient balance.")
                                                        .date(LocalDate.now())
                                                        .senderId(actor.employeeId())
                                                        .receiverId(leave.getEmployee().getId())
                                                        .targetRole("ROLE_EMPLOYEE")
                                                        .clickAction("/leaves")
                                                        .build()
                                        );
                                } else {
                                        markAttendanceAsLeave(leave);
                                }
                        }
                        case "REJECT" -> leave.setStatus(LeaveStatus.REJECTED);
                        case "CANCEL" -> leave.setStatus(LeaveStatus.CANCELLED);
                        default -> throw new IllegalArgumentException("Invalid action: " + action);


                }

                leave.setManagerComment(normalizeComment(actionRequest.getComment()));
                leave.setActionOn(LocalDate.now());

                leave.setActionById(actor.employeeId());
                leave.setActionByName(actor.name());

                Leave updatedLeave = leaveRepository.save(leave);

                Employee employee = updatedLeave.getEmployee();

                if (employee != null && employee.getEmail() != null) {

                        leaveEmailService.sendLeaveEmail(
                                employee.getEmail(),
                                updatedLeave,
                                actor.name(),
                                updatedLeave.getStatus().name()
                        );
                }

                log.info("Leave action processed - LeaveID: {}, Action: {}, Status: {}",
                                leaveId, action, leave.getStatus());

                try {
                        if (leave.getEmployee() == null) {
                                log.warn("Leave has null employee reference. Cannot send notification.");
                                return DtoMapper.toDto(updatedLeave);
                        }

                        String msg = "Your leave request has been " + leave.getStatus() +
                                        " by " + actor.name() + " (" + actor.designation() + ")";

                        NotificationRequestDto notification = NotificationRequestDto.builder()
                                        .type("ALERT")
                                        .title("Leave " + leave.getStatus())
                                        .date(LocalDate.now())
                                        .message(msg)
                                        .senderId(actor.employeeId())
                                        .receiverId(leave.getEmployee().getId())
                                        .targetRole("ROLE_EMPLOYEE")
                                .clickAction("/leaves")
                                        .build();

                        notificationService.sendNotification(notification);
                        String title = "Leave " + leave.getStatus();
                        String message = String.format(
                                "Hello %s, your leave request (%s to %s) has been %s by %s.",
                                leave.getEmployee().getFirstName(),
                                leave.getStartDate(),
                                leave.getEndDate(),
                                leave.getStatus(),
                                actor.name()
                        );

                        User user = userRepository.findByEmployee(leave.getEmployee()).orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

                        if (user != null && user.getFcmToken() != null) {
                                fcmService.sendPushNotification(
                                        user.getFcmToken(),
                                        title,
                                        message,
                                        "/leaves"
                                );
                        }
                        log.debug("Leave action notification sent to employee: {}", leave.getEmployee().getId());
                } catch (Exception e) {
                        log.error("Failed to send leave notification to employee: {}", e.getMessage(), e);
                }

                return DtoMapper.toDto(updatedLeave);
        }

        @Transactional
        @Override
        public LeaveResponseDto updateLeave(UUID leaveId, LeaveRequestDto request) {
                validateLeaveRequest(request);

                Leave leave = leaveRepository.findById(leaveId)
                        .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));

                if (leave.getStatus() != LeaveStatus.PENDING) {
                        throw new IllegalStateException("Only pending leave requests can be edited");
                }

                User currentUser = getCurrentUser();
                boolean canManageAnyLeave = isAdminOrHr(currentUser);
                UUID currentEmployeeId = currentUser.getEmployee() != null ? currentUser.getEmployee().getId() : null;

                if (!canManageAnyLeave && (currentEmployeeId == null || !currentEmployeeId.equals(leave.getEmployee().getId()))) {
                        throw new IllegalStateException("You can edit only your own pending leave request");
                }

                Employee employee = leave.getEmployee();
                if (request.getEmployeeId() != null && !request.getEmployeeId().equals(employee.getId())) {
                        if (!canManageAnyLeave) {
                                throw new IllegalStateException("Only Admin or HR can move leave to another employee");
                        }
                        employee = employeeRepository.findById(request.getEmployeeId())
                                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
                }

                validateAttendanceConflict(
                        employee.getId(),
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getHalfDayType(),
                        false
                );

                LeaveType leaveType = parseLeaveType(request.getLeaveType());

                if (leaveType == LeaveType.CASUAL
                        && (request.getHalfDayType() == null || request.getHalfDayType().isBlank())
                        && !request.getStartDate().isAfter(LocalDate.now())) {
                        throw new IllegalArgumentException("Casual leave must be applied in advance");
                }

                applyLeaveDatesAndDays(leave, request);

                boolean overlap = leaveRepository.existsByEmployeeIdAndDateRangeExcludingLeave(
                        employee.getId(),
                        request.getStartDate(),
                        request.getEndDate(),
                        leaveId
                );

                if (overlap) {
                        throw new IllegalArgumentException("Leave already exists for selected date");
                }

                leave.setEmployee(employee);
                leave.setLeaveType(leaveType);
                leave.setReason(normalizeComment(request.getReason()));

                Leave updatedLeave = leaveRepository.save(leave);
                log.info("Leave edited - LeaveID: {} | Employee: {} | Period: {} to {}",
                        leaveId, employee.getId(), request.getStartDate(), request.getEndDate());

                return DtoMapper.toDto(updatedLeave);
        }

        @Override
        public void deleteLeave(UUID leaveId) {

                Leave leave = leaveRepository.findById(leaveId)
                        .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));

                leave.setStatus(LeaveStatus.CANCELLED);
                leaveRepository.save(leave);

                leaveEmailService.sendLeaveEmail(
                        leave.getEmployee().getEmail(),
                        leave,
                        "System",
                        "DELETED"
                );

                log.info("Leave cancelled instead of deleting - LeaveId: {}", leaveId);
        }


        @Override
        public List<LeaveResponseDto> getLeavesForEmployee(UUID employeeId) {
                return leaveRepository
                                .findByEmployeeId(employeeId,
                                                Sort.by(Sort.Direction.DESC, "appliedOn"))
                                .stream()
                                .map(DtoMapper::toDto)
                                .collect(Collectors.toList());
        }

        @Override
        public List<LeaveResponseDto> getPendingLeaves() {
                return leaveRepository
                                .findByStatus(LeaveStatus.PENDING,
                                                Sort.by(Sort.Direction.DESC, "appliedOn"))
                                .stream()
                                .map(DtoMapper::toDto)
                                .collect(Collectors.toList());
        }

        @Override
        public List<LeaveResponseDto> getAllLeaves() {
                return leaveRepository
                                .findAll(Sort.by(Sort.Direction.DESC, "appliedOn"))
                                .stream()
                                .map(DtoMapper::toDto)
                                .collect(Collectors.toList());
        }

        private void markAttendanceAsLeave(Leave leave) {

                Employee employee = leave.getEmployee();
                LocalDate start = leave.getStartDate();
                LocalDate end = leave.getEndDate();

                for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

                        boolean isWeekend =
                                date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                                        date.getDayOfWeek() == DayOfWeek.SUNDAY;

                        boolean isHoliday = holidayRepository.existsByDate(date);

                        if (isWeekend || isHoliday) continue;

                        Attendance attendance = attendanceRepository
                                .findByEmployeeIdAndDate(employee.getId(), date)
                                .orElse(new Attendance());

                        attendance.setEmployee(employee);
                        attendance.setDate(date);

                        if (leave.getHalfDayType() != null) {
                                boolean hasCheckIn = attendance.getCheckInTime() != null;

                                if (!hasCheckIn) {
                                        attendance.setStatus(Attendance.AttendanceStatus.HALF_DAY_LEAVE);
                                        attendance.setWorkedTime("00:00");
                                } else {
                                        attendance.setStatus(Attendance.AttendanceStatus.HALF_DAY_BOTH);
                                }
                        } else {
                                attendance.setStatus(Attendance.AttendanceStatus.ON_LEAVE);
                                attendance.setCheckInTime(null);
                                attendance.setCheckOutTime(null);
                                attendance.setHoursWorked(0L);
                                attendance.setMinutesWorked(0L);
                                attendance.setTotalMinutes(0L);
                                attendance.setBreakMinutes(0L);
                                attendance.setOvertimeMinutes(0L);
                                attendance.setWorkedTime("00:00");
                                attendance.setLate(false);
                                attendance.setLateLogin(false);
                        }

                        attendanceRepository.save(attendance);
                }
        }

        private boolean isFullDayLeave(Leave leave) {
                return leave.getHalfDayType() == null;
        }

        private boolean hasAttendanceToOverwrite(Leave leave) {

                Employee employee = leave.getEmployee();
                LocalDate start = leave.getStartDate();
                LocalDate end = leave.getEndDate();

                for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

                        boolean isWeekend =
                                date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                                        date.getDayOfWeek() == DayOfWeek.SUNDAY;

                        boolean isHoliday = holidayRepository.existsByDate(date);

                        if (isWeekend || isHoliday) continue;

                        Attendance attendance = attendanceRepository
                                .findByEmployeeIdAndDate(employee.getId(), date)
                                .orElse(null);

                        if (attendance == null) continue;

                        Attendance.AttendanceStatus status = attendance.getStatus();

                        if (status == Attendance.AttendanceStatus.ON_LEAVE) continue;

                        if (attendance.getCheckInTime() != null || attendance.getCheckOutTime() != null) {
                                return true;
                        }

                        if (status == Attendance.AttendanceStatus.ONLINE ||
                                status == Attendance.AttendanceStatus.PRESENT ||
                                status == Attendance.AttendanceStatus.HALF_DAY ||
                                status == Attendance.AttendanceStatus.HALF_DAY_PRESENT ||
                                status == Attendance.AttendanceStatus.HALF_DAY_MORNING ||
                                status == Attendance.AttendanceStatus.HALF_DAY_AFTERNOON ||
                                status == Attendance.AttendanceStatus.HALF_DAY_BOTH) {
                                return true;
                        }
                }

                return false;
        }

        private double getUsedLeaves(UUID employeeId, LeaveType type, int year) {

                List<Leave> leaves = leaveRepository
                        .findByEmployeeIdAndLeaveTypeAndStatus(
                                employeeId,
                                type,
                                LeaveStatus.APPROVED
                        );

                return leaves.stream()
                        .filter(l -> l.getStartDate().getYear() == year)
                        .mapToDouble(Leave::getDays)
                        .sum();
        }


        private int calculateWorkingDays(LocalDate start, LocalDate end) {

                List<Holiday> holidays = holidayRepository.findByDateBetween(start, end);

                int count = 0;

                Set<LocalDate> holidayDates = holidays.stream()
                        .map(Holiday::getDate)
                        .collect(Collectors.toSet());

                for(LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

                        boolean isWeekend =
                                date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                                        date.getDayOfWeek() == DayOfWeek.SUNDAY;

                        boolean isHoliday = holidayDates.contains(date);

                        if(!isWeekend && !isHoliday){
                                count++;
                        }
                }

                return count;
        }

//        private int calculateMonthlyAccruedLeaves(int yearlyLimit) {
//
//                int currentMonth = LocalDate.now().getMonthValue();
//
//                double monthly = (double) yearlyLimit / 12;
//
//                return (int) Math.floor(monthly * currentMonth);
//        }


        @Override
        public LeaveSummaryDto getLeaveSummary() {

                long total = leaveRepository.count();

                long pending = leaveRepository.countByStatus(LeaveStatus.PENDING);

                long approved = leaveRepository.countByStatus(LeaveStatus.APPROVED);

                long rejected = leaveRepository.countByStatus(LeaveStatus.REJECTED);

                LocalDate today = LocalDate.now();

                long onLeaveToday = leaveRepository
                        .countByStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatus(
                                today,
                                today,
                                LeaveStatus.APPROVED
                        );

                return LeaveSummaryDto.builder()
                        .totalLeaves(total)
                        .pendingLeaves(pending)
                        .approvedLeaves(approved)
                        .rejectedLeaves(rejected)
                        .employeesOnLeaveToday(onLeaveToday)
                        .build();
        }

        public LeaveBalanceDto getLeaveBalance(UUID employeeId) {

                int year = LocalDate.now().getYear();

                double casualPerMonth = 0.5;

                double  accruedCL = calculateCasualAccruedLeaves();

                int totalSL = MAX_SICK_LEAVES;

                double usedCL = getUsedLeaves(employeeId, LeaveType.CASUAL, year);
                double usedSL = getUsedLeaves(employeeId, LeaveType.SICK, year);

                int carryForwardCL = getCarryForwardCasual(employeeId, year);

                double totalCasual = accruedCL + carryForwardCL;

                double  remainingCL = Math.max(totalCasual - usedCL, 0);
                double remainingSL = Math.max(totalSL - usedSL, 0);

                return LeaveBalanceDto.builder()
                        .totalCasual(totalCasual)
                        .usedCasual(usedCL)
                        .remainingCasual(remainingCL)
                        .totalSick(totalSL)
                        .usedSick(usedSL)
                        .remainingSick(remainingSL)
                        .casualPerMonth(casualPerMonth)
                        .build();
        }

        private double calculateCasualAccruedLeaves() {

                int currentMonth = LocalDate.now().getMonthValue();

                return currentMonth * CASUAL_PER_MONTH;
        }


        private int getCarryForwardCasual(UUID employeeId, int year) {

                int systemStartYear = 2026;

                // No carry forward in first year
                if (year == systemStartYear) {
                        return 0;
                }

                int lastYear = year - 1;

                int lastYearTotal = MAX_CASUAL_LEAVES;
                double  usedLastYear = getUsedLeaves(employeeId, LeaveType.CASUAL, lastYear);

                double remaining = lastYearTotal - usedLastYear;

                return (int) Math.max(remaining, 0);
        }

        private void validateLeaveRequest(LeaveRequestDto request) {
                if (request == null) {
                        throw new IllegalArgumentException("Leave request is required");
                }
                if (request.getStartDate() == null) {
                        throw new IllegalArgumentException("Start date is required");
                }
                if (request.getEndDate() == null) {
                        throw new IllegalArgumentException("End date is required");
                }
                if (request.getEndDate().isBefore(request.getStartDate())) {
                        throw new IllegalArgumentException("End date cannot be before start date");
                }
                if (request.getLeaveType() == null || request.getLeaveType().isBlank()) {
                        throw new IllegalArgumentException("Leave type is required");
                }
        }

        private LeaveType parseLeaveType(String leaveType) {
                try {
                        return LeaveType.valueOf(leaveType.trim().toUpperCase());
                } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid leave type");
                }
        }

        private void applyLeaveDatesAndDays(Leave leave, LeaveRequestDto request) {
                leave.setStartDate(request.getStartDate());
                leave.setEndDate(request.getEndDate());
                leave.setHalfDayType(null);
                leave.setHalfDay(false);

                if (request.getHalfDayType() != null && !request.getHalfDayType().isBlank()) {
                        if (!request.getStartDate().isEqual(request.getEndDate())) {
                                throw new IllegalArgumentException("Half day leave must be single day");
                        }

                        LocalDate date = request.getStartDate();
                        boolean isWeekend =
                                date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                                        date.getDayOfWeek() == DayOfWeek.SUNDAY;

                        if (isWeekend) {
                                throw new IllegalArgumentException("Cannot apply half day leave on weekends");
                        }

                        if (holidayRepository.existsByDate(date)) {
                                throw new IllegalArgumentException("Cannot apply half day leave on holidays");
                        }

                        try {
                                leave.setHalfDayType(Leave.HalfDayType.valueOf(request.getHalfDayType().trim().toUpperCase()));
                        } catch (Exception e) {
                                throw new IllegalArgumentException("Invalid half day type");
                        }

                        leave.setHalfDay(true);
                        leave.setDays(0.5);
                        return;
                }

                int days = calculateWorkingDays(request.getStartDate(), request.getEndDate());
                if (days <= 0) {
                        throw new IllegalArgumentException("Selected leave dates do not include any working days");
                }
                leave.setDays(days);
        }

        private String normalizeLeaveAction(String action) {
                if (action == null || action.isBlank()) {
                        throw new IllegalArgumentException("Leave action is required");
                }

                return switch (action.trim().toUpperCase()) {
                        case "APPROVE", "APPROVED" -> "APPROVE";
                        case "REJECT", "REJECTED" -> "REJECT";
                        case "CANCEL", "CANCELLED" -> "CANCEL";
                        default -> throw new IllegalArgumentException("Invalid action: " + action);
                };
        }

        private String normalizeComment(String comment) {
                if (comment == null) {
                        return null;
                }

                String trimmed = comment.trim();
                if (trimmed.length() > MAX_MANAGER_COMMENT_LENGTH) {
                        throw new IllegalArgumentException("Comment cannot exceed " + MAX_MANAGER_COMMENT_LENGTH + " characters");
                }

                return trimmed.isEmpty() ? null : trimmed;
        }

        private User getCurrentUser() {
                User user = getAuthenticatedUserOrNull();
                if (user == null) {
                        throw new IllegalStateException("Authentication is required");
                }

                return user;
        }

        private User getAuthenticatedUserOrNull() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication == null ||
                        authentication.getName() == null ||
                        !authentication.isAuthenticated() ||
                        "anonymousUser".equals(authentication.getName())) {
                        return null;
                }

                return userRepository.findByEmail(authentication.getName()).orElse(null);
        }

        private LeaveActionActor resolveLeaveActionActor(LeaveActionRequestDto actionRequest, User authenticatedUser) {
                if (authenticatedUser != null && authenticatedUser.getEmployee() != null) {
                        if (actionRequest.getActorEmployeeId() != null &&
                                !actionRequest.getActorEmployeeId().equals(authenticatedUser.getEmployee().getId())) {
                                throw new IllegalStateException("Actor employee id does not match the logged-in user");
                        }

                        return new LeaveActionActor(authenticatedUser.getEmployee(), authenticatedUser);
                }

                if (authenticatedUser != null) {
                        return new LeaveActionActor(null, authenticatedUser);
                }

                if (actionRequest.getActorEmployeeId() == null) {
                        throw new IllegalArgumentException("Actor employee id is required");
                }

                Employee actorEmployee = employeeRepository.findById(actionRequest.getActorEmployeeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Actor (Manager/HR/Admin) not found"));

                return new LeaveActionActor(actorEmployee, null);
        }

        private void validateLeaveActionActor(LeaveActionActor actor) {
                User actorUser = actor.user() != null
                        ? actor.user()
                        : userRepository.findByEmployee(actor.employee()).orElse(null);

                if (actorUser == null) {
                        return;
                }

                if (!isAdminHrOrManager(actorUser)) {
                        throw new IllegalStateException("Only Admin, HR, or Manager can approve or reject leave");
                }
        }

        private record LeaveActionActor(Employee employee, User user) {
                private UUID employeeId() {
                        return employee != null ? employee.getId() : null;
                }

                private String name() {
                        if (employee != null) {
                                String firstName = employee.getFirstName() != null ? employee.getFirstName() : "";
                                String lastName = employee.getLastName() != null ? employee.getLastName() : "";
                                String fullName = (firstName + " " + lastName).trim();

                                if (!fullName.isBlank()) {
                                        return fullName;
                                }
                        }

                        if (user != null && user.getUsername() != null && !user.getUsername().isBlank()) {
                                return user.getUsername();
                        }

                        if (user != null && user.getEmail() != null && !user.getEmail().isBlank()) {
                                return user.getEmail();
                        }

                        return "Authorized approver";
                }

                private String designation() {
                        if (employee != null && employee.getDesignation() != null && !employee.getDesignation().isBlank()) {
                                return employee.getDesignation();
                        }

                        return user != null && user.getRole() != null ? user.getRole().name().replace("ROLE_", "") : "Approver";
                }
        }

        private boolean isAdminOrHr(User user) {
                return user.getRole() == User.Role.ROLE_ADMIN || user.getRole() == User.Role.ROLE_HR;
        }

        private boolean isAdminHrOrManager(User user) {
                return isAdminOrHr(user) || user.getRole() == User.Role.ROLE_MANAGER;
        }

        private void validateAttendanceConflict(UUID employeeId,
                                                LocalDate start,
                                                LocalDate end,
                                                String halfDayType,
                                                boolean allowFullDayAttendanceOverride) {

                for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

                        Attendance attendance = attendanceRepository
                                .findByEmployeeIdAndDate(employeeId, date)
                                .orElse(null);

                        if (attendance == null) continue;

                        boolean hasCheckIn = attendance.getCheckInTime() != null;
                        boolean hasCheckOut = attendance.getCheckOutTime() != null;

                        Attendance.AttendanceStatus status = attendance.getStatus();

                        // FULL DAY LEAVE
                        if (halfDayType == null || halfDayType.isBlank()) {

                                if (status == Attendance.AttendanceStatus.ON_LEAVE) {

                                        throw new IllegalStateException(
                                                "Leave already applied for " + date
                                        );
                                }

                                if (!allowFullDayAttendanceOverride &&
                                        (hasCheckIn || hasCheckOut ||
                                                status == Attendance.AttendanceStatus.PRESENT ||
                                                status == Attendance.AttendanceStatus.HALF_DAY_MORNING ||
                                                status == Attendance.AttendanceStatus.HALF_DAY_AFTERNOON)) {

                                        throw new IllegalStateException(
                                                "Cannot apply full-day leave. Attendance already exists for " + date
                                        );
                                }
                        }

                        // HALF DAY LEAVE
                        else {

                                if (status == Attendance.AttendanceStatus.ON_LEAVE) {
                                        throw new IllegalStateException(
                                                "Full-day leave already applied for " + date
                                        );
                                }

//                                if (hasCheckIn && hasCheckOut) {
//                                        throw new IllegalStateException(
//                                                "Cannot apply half-day leave. Full attendance already exists for " + date
//                                        );
//                                }

                                double workedHours = getWorkedHours(attendance.getWorkedTime());


                                if ("AFTERNOON".equalsIgnoreCase(halfDayType)) {

                                        if (!hasCheckIn) {
                                                throw new IllegalStateException(
                                                        "Check-in required for afternoon half-day leave on " + date
                                                );
                                        }

                                        if (workedHours > 6) {
                                                throw new IllegalStateException(
                                                        "Cannot apply half-day leave after working more than 6 hours on " + date
                                                );
                                        }

                                        if (hasCheckOut && workedHours < 4) {
                                                throw new IllegalStateException(
                                                        "Minimum 4 hours required for half-day leave on " + date
                                                );
                                        }

                                        if (status == Attendance.AttendanceStatus.HALF_DAY_AFTERNOON) {
                                                throw new IllegalStateException(
                                                        "Afternoon leave already applied for " + date
                                                );
                                        }
                                }
                                else if ("MORNING".equalsIgnoreCase(halfDayType)) {

                                        if (hasCheckIn) {
                                                throw new IllegalStateException(
                                                        "Cannot apply morning leave after check-in for " + date
                                                );
                                        }

                                        if (status == Attendance.AttendanceStatus.HALF_DAY_MORNING) {
                                                throw new IllegalStateException(
                                                        "Morning leave already applied for " + date
                                                );
                                        }
                                }
                        }
                }
        }

        private double getWorkedHours(String workedTime) {
                if (workedTime == null || workedTime.isBlank()) return 0;

                String[] parts = workedTime.split(":");
                int hours = Integer.parseInt(parts[0]);
                int minutes = Integer.parseInt(parts[1]);

                return hours + (minutes / 60.0);
        }

        @Override
        public LeaveResponseDto applyLeaveByHR(LeaveRequestDto request, UUID hrEmployeeId) {

                validateLeaveRequest(request);
                if (request.getEmployeeId() == null) {
                        throw new IllegalArgumentException("Employee id is required");
                }
                if (hrEmployeeId == null) {
                        throw new IllegalArgumentException("HR employee id is required");
                }

                Employee employee = employeeRepository.findById(request.getEmployeeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

                Employee hr = employeeRepository.findById(hrEmployeeId)
                        .orElseThrow(() -> new ResourceNotFoundException("HR not found"));

                // Validate attendance conflicts
                validateAttendanceConflict(
                        employee.getId(),
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getHalfDayType(),
                        true
                );

                LeaveType leaveType = parseLeaveType(request.getLeaveType());

                Leave leave = Leave.builder()
                        .employee(employee)
                        .startDate(request.getStartDate())
                        .endDate(request.getEndDate())
                        .leaveType(leaveType)
                        .reason(request.getReason())
                        .status(LeaveStatus.APPROVED)
                        .appliedOn(LocalDate.now())
                        .build();

                // Handle half-day or full-day
                if (request.getHalfDayType() != null && !request.getHalfDayType().isBlank()) {

                        if (!request.getStartDate().isEqual(request.getEndDate())) {
                                throw new IllegalArgumentException("Half day leave must be single day");
                        }

                        leave.setHalfDayType(Leave.HalfDayType.valueOf(request.getHalfDayType().toUpperCase()));
                        leave.setDays(0.5);

                } else {
                        int days = calculateWorkingDays(request.getStartDate(), request.getEndDate());
                        leave.setDays(days);
                }

                // Prevent overlap
                boolean overlap = leaveRepository.existsByEmployeeIdAndDateRange(
                        employee.getId(),
                        request.getStartDate(),
                        request.getEndDate()
                );

                if (overlap) {
                        throw new IllegalArgumentException("Leave already exists for selected date");
                }

                // CASUAL LEAVE BALANCE HANDLING =====
                UUID employeeId = employee.getId();
                int year = request.getStartDate().getYear();
                double requestedDays = leave.getDays();

                Leave unpaidLeave = null;

                if (leaveType == LeaveType.CASUAL) {

                        double usedCL = getUsedLeaves(employeeId, LeaveType.CASUAL, year);
                        double accruedCL = calculateCasualAccruedLeaves();
                        int carryForwardCL = getCarryForwardCasual(employeeId, year);

                        double remainingCL = Math.max(accruedCL + carryForwardCL - usedCL, 0);

                        if (remainingCL <= 0) {
                                leave.setLeaveType(LeaveType.UNPAID);
                        }

                        else if (remainingCL < requestedDays) {

                                double unpaidDays = requestedDays - remainingCL;
                                LocalDate originalEndDate = leave.getEndDate();

                                if (remainingCL >= 1) {

                                        LocalDate paidEndDate = leave.getStartDate()
                                                .plusDays((long) remainingCL - 1);

                                        leave.setEndDate(paidEndDate);
                                        leave.setDays(remainingCL);

                                        unpaidLeave = Leave.builder()
                                                .employee(employee)
                                                .startDate(paidEndDate.plusDays(1))
                                                .endDate(originalEndDate)
                                                .leaveType(LeaveType.UNPAID)
                                                .days(unpaidDays)
                                                .status(LeaveStatus.APPROVED)
                                                .appliedOn(LocalDate.now())
                                                .reason("Auto-converted due to insufficient balance")
                                                .build();

                                } else {

                                        leave.setEndDate(leave.getStartDate());
                                        leave.setDays(remainingCL);

                                        unpaidLeave = Leave.builder()
                                                .employee(employee)
                                                .startDate(leave.getStartDate().plusDays(1))
                                                .endDate(originalEndDate)
                                                .leaveType(LeaveType.UNPAID)
                                                .days(unpaidDays)
                                                .status(LeaveStatus.APPROVED)
                                                .appliedOn(LocalDate.now())
                                                .reason("Auto-converted due to insufficient balance")
                                                .build();
                                }
                        }
                }

                // Set action details
                leave.setActionById(hr.getId());
                leave.setActionByName(hr.getFirstName() + " " + hr.getLastName());
                leave.setActionOn(LocalDate.now());

                // Save leave
                Leave savedLeave = leaveRepository.save(leave);

                if (unpaidLeave != null) {
                        leaveRepository.save(unpaidLeave);
                        markAttendanceAsLeave(savedLeave);
                        markAttendanceAsLeave(unpaidLeave);
                } else {
                        markAttendanceAsLeave(savedLeave);
                }

                log.info("HR applied leave - Employee: {} | Period: {} to {}",
                        employee.getId(), request.getStartDate(), request.getEndDate());

                // EMAIL NOTIFICATION
                if (employee.getEmail() != null) {
                        leaveEmailService.sendLeaveEmail(
                                employee.getEmail(),
                                savedLeave,
                                hr.getFirstName() + " " + hr.getLastName(),
                                "APPROVED"
                        );
                }

                if (hr.getEmail() != null) {
                        leaveEmailService.sendLeaveEmail(
                                hr.getEmail(),
                                savedLeave,
                                hr.getFirstName() + " " + hr.getLastName(),
                                "APPLIED_BY_HR"
                        );
                }

                //  SYSTEM NOTIFICATION
                try {
                        String message = "Your leave has been approved by HR (" +
                                hr.getFirstName() + ")";

                        NotificationRequestDto notification = NotificationRequestDto.builder()
                                .type("ALERT")
                                .title("Leave Approved")
                                .message(message)
                                .date(LocalDate.now())
                                .senderId(hr.getId())
                                .receiverId(employee.getId())
                                .targetRole("ROLE_EMPLOYEE")
                                .clickAction("/leaves")
                                .build();

                        notificationService.sendNotification(notification);

                        // FCM PUSH
                        User user = userRepository.findByEmployee(employee)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                        if (user.getFcmToken() != null) {
                                fcmService.sendPushNotification(
                                        user.getFcmToken(),
                                        "Leave Approved",
                                        message,
                                        "/leaves"
                                );
                        }

                } catch (Exception e) {
                        log.error("Failed to send notification: {}", e.getMessage(), e);
                }

                return DtoMapper.toDto(savedLeave);
        }

=======
    private final LeaveRepository leaveRepository;
    private final NotificationService notificationService;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    @Override
    public LeaveResponseDto applyLeave(LeaveRequestDto request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Leave leave = Leave.builder()
                .employee(employee)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .leaveType(LeaveType.valueOf(request.getLeaveType().toUpperCase()))
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .appliedOn(LocalDate.now())
                .build();

        Leave savedLeave = leaveRepository.save(leave);
        log.info("Leave applied - Employee: {} | Period: {} to {}",
                employee.getId(), request.getStartDate(), request.getEndDate());

        List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);
        admins.forEach(admin -> {
            try {
                if (admin.getEmployee() == null) {
                    log.warn("Admin {} has no employee mapping, skipping notification", admin.getId());
                    return;
                }

                NotificationRequestDto notification = NotificationRequestDto.builder()
                        .type("INFO")
                        .title("New Leave Request")
                        .message(String.format("%s %s applied leave from %s to %s",
                                employee.getFirstName(), employee.getLastName(),
                                request.getStartDate(), request.getEndDate()))
                        .date(LocalDate.now())
                        .senderId(employee.getId())
                        .receiverId(admin.getEmployee().getId())
                        .targetRole("ROLE_ADMIN")
                        .build();

                notificationService.sendNotification(notification);
                log.debug("Notification sent to admin userId: {}", admin.getId());
            } catch (Exception e) {
                log.error("Failed to send leave notification to admin {}: {}", admin.getId(), e.getMessage(), e);
            }
        });

        return DtoMapper.toDto(savedLeave);
    }

    @Override
    public LeaveResponseDto actOnLeave(UUID leaveId, LeaveActionRequestDto actionRequest) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));

        Employee actor = employeeRepository.findById(actionRequest.getActorEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Actor (Manager/HR/Admin) not found"));

        String action = actionRequest.getAction().toUpperCase();
        switch (action) {
            case "APPROVE" -> leave.setStatus(LeaveStatus.APPROVED);
            case "REJECT" -> leave.setStatus(LeaveStatus.REJECTED);
            case "CANCEL" -> leave.setStatus(LeaveStatus.CANCELLED);
            default -> throw new IllegalArgumentException("Invalid action: " + action);
        }

        leave.setManagerComment(actionRequest.getComment());
        leave.setActionOn(LocalDate.now());

        Leave updatedLeave = leaveRepository.save(leave);
        log.info("Leave action processed - LeaveID: {}, Action: {}, Status: {}",
                leaveId, action, leave.getStatus());

        try {
            if (leave.getEmployee() == null) {
                log.warn("Leave has null employee reference. Cannot send notification.");
                return DtoMapper.toDto(updatedLeave);
            }

            String msg = "Your leave request has been " + leave.getStatus() +
                    " by " + actor.getFirstName() + " (" + actor.getDesignation() + ")";

            NotificationRequestDto notification = NotificationRequestDto.builder()
                    .type("ALERT")
                    .title("Leave " + leave.getStatus())
                    .date(LocalDate.now())
                    .message(msg)
                    .senderId(actor.getId())
                    .receiverId(leave.getEmployee().getId())
                    .targetRole("ROLE_EMPLOYEE")
                    .build();

            notificationService.sendNotification(notification);
            log.debug("Leave action notification sent to employee: {}", leave.getEmployee().getId());
        } catch (Exception e) {
            log.error("Failed to send leave notification to employee: {}", e.getMessage(), e);
        }

        return DtoMapper.toDto(updatedLeave);
    }

    @Override
    public List<LeaveResponseDto> getLeavesForEmployee(UUID employeeId) {
        return leaveRepository
                .findByEmployeeId(employeeId,
                        Sort.by(Sort.Direction.DESC, "appliedOn"))
                .stream()
                .map(DtoMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeaveResponseDto> getPendingLeaves() {
        return leaveRepository
                .findByStatus(LeaveStatus.PENDING,
                        Sort.by(Sort.Direction.DESC, "appliedOn"))
                .stream()
                .map(DtoMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeaveResponseDto> getAllLeaves() {
        return leaveRepository
                .findAll(Sort.by(Sort.Direction.DESC, "appliedOn"))
                .stream()
                .map(DtoMapper::toDto)
                .collect(Collectors.toList());
    }
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
