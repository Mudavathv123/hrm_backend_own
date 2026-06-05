package com.hrms.hrm.util;

import com.hrms.hrm.dto.*;
<<<<<<< HEAD
import com.hrms.hrm.model.*;
import com.hrms.hrm.service.FileStorageService;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

public class DtoMapper {

    /* ================= EMPLOYEE ================= */

    public static EmployeeResponseDto toDto(Employee employee) {
        return EmployeeResponseDto.builder()
                .id(employee.getId())
                .employeeId(employee.getEmployeeId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .address(employee.getAddress())
                .isActive(employee.getIsActive())
                .avatar(employee.getAvatar() != null ? employee.getAvatar() : "https://d1ujpx8cjlbvx.cloudfront.net/defaults/avatar.png")
                .designation(employee.getDesignation())
                .gender(employee.getGender())
                .joiningDate(employee.getJoiningDate())
                .dateOfBirth(employee.getDateOfBirth())
                .resignationDate(employee.getResignationDate())
                .resignationReason(employee.getResignationReason())
                .departmentName(employee.getDepartment() != null ? employee.getDepartment().getName() : "Not Assigned")
                .build();
    }

    public static Employee toEntity(EmployeeRequestDto request) {
        return Employee.builder()
                .employeeId(request.getEmployeeId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .gender(request.getGender())
                .address(request.getAddress())
                .designation(request.getDesignation())
                .joiningDate(request.getJoiningDate())
                .dateOfBirth(request.getDateOfBirth())
                .build();
    }

    /* ================= DEPARTMENT ================= */

    public static DepartmentResponseDto toDto(Department department) {
        return DepartmentResponseDto.builder()
                .id(department.getId())
                .name(department.getName())
                .build();
    }

    public static Department toEntity(DepartmentRequestDto request) {
        return Department.builder()
                .name(request.getName())
                .build();
    }

    /* ================= ATTENDANCE ================= */

    public static AttendanceResponseDto toDto(Attendance attendance) {
        if (attendance == null) return null;
        Instant checkIn = attendance.getCheckInTime();
        Instant checkOut = attendance.getCheckOutTime() != null ? attendance.getCheckOutTime() : Instant.now();
        long workedMinutes = 0;
        if (checkIn != null) {
            workedMinutes = Duration.between(checkIn, checkOut).toMinutes();
            if (attendance.getBreakMinutes() != null) workedMinutes -= attendance.getBreakMinutes();
            if (workedMinutes < 0) workedMinutes = 0;
        }
        String workedTimeFormatted = String.format("%02d:%02d", workedMinutes / 60, workedMinutes % 60);
        String checkInTime = checkIn != null ? checkIn.atZone(ZoneId.systemDefault()).toLocalTime().toString() : null;
        String checkOutTime = attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().atZone(ZoneId.systemDefault()).toLocalTime().toString() : null;
        return AttendanceResponseDto.builder()
                .id(attendance.getId())
                .employeeId(attendance.getEmployee().getId())
                .firstName(attendance.getEmployee().getFirstName())
                .lastName(attendance.getEmployee().getLastName())
                .employeeCode(attendance.getEmployee().getEmployeeId())
                .date(attendance.getDate())
                .checkInTime(checkInTime)
                .checkOutTime(checkOutTime)
                .attendanceStatus(attendance.getStatus() != null ? attendance.getStatus().name() : Attendance.AttendanceStatus.ONLINE.name())
                .workedTime(workedTimeFormatted)
                .workMode(attendance.getWorkMode() != null ? attendance.getWorkMode().name() : "OFFICE")
                .late(attendance.getLate())
                .build();
    }

    /* ================= TASK ================= */

    public static TaskResponseDto toDto(Task task, FileStorageService fileStorageService) {
        return TaskResponseDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .startDate(task.getStartDate())
                .dueDate(task.getDueDate())
                .priority(task.getPriority().name())
                .status(task.getStatus().name())
                .assignedToEmployeeId(task.getAssignedTo().getId())
                .assignedToEmployeeName(task.getEmployeeName())
                .employeeCode(task.getAssignedTo().getEmployeeId())
                .projectName(task.getProjectName())
                .attachments(task.getAttachments() != null ? task.getAttachments().stream().map(file -> FileAttachmentDto.builder().id(file.getId()).fileName(file.getFileName()).fileType(file.getFileType()).fileSize(file.getFileSize()).downloadUrl("/api/tasks/attachments/" + file.getId() + "/download").module("TASK").referenceId(task.getId()).uploadedAt(file.getUploadedAt()).build()).toList() : null)
                .build();
    }

    /* ================= LEAVE ================= */

    public static LeaveResponseDto toDto(Leave leave) {
        return LeaveResponseDto.builder()
                .id(leave.getId())
                .employeeId(leave.getEmployee().getId())
                .employeeCode(leave.getEmployee().getEmployeeId())
                .employeeName(leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .leaveType(leave.getLeaveType().name())
                .halfDayType(leave.getHalfDayType() != null ? leave.getHalfDayType().name() : null )
                .status(leave.getStatus().name())
                .reason(leave.getReason())
                .days(leave.getDays())
                .managerComment(leave.getManagerComment())
                .appliedOn(leave.getAppliedOn())
                .actionOn(leave.getActionOn())
                .actionByName(leave.getActionByName())
                .build();
    }

    public static NotificationResponseDto toDto(Notification n) {
        return NotificationResponseDto.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType().name())
                .date(n.getDate())
                .read(n.isRead())
                .senderId(n.getSender().getId())
                .receiverId(n.getReceiver().getId())
                .senderName(n.getSender().getFirstName())
                .receiverName(n.getReceiver().getFirstName())
                .targetRole(n.getTargetRole().name())
                .build();
    }

    public static EodResponseDto toDto(EodReport eod, FileStorageService fileStorageService) {
        return EodResponseDto.builder()
                .id(eod.getId())
                .employeeName(eod.getEmployeeName())
                .employeeCode(eod.getEmployeeCode())
                .employeeId(eod.getEmployeeId())
                .date(eod.getDate())
                .workSummary(eod.getWorkSummary())
                .blockers(eod.getBlockers())
                .status(eod.getStatus().name())
                .attachments(eod.getAttachments() != null ? eod.getAttachments().stream().map(file -> FileAttachmentDto.builder().id(file.getId()).fileName(file.getFileName()).fileType(file.getFileType()).fileSize(file.getFileSize()).downloadUrl("/api/eod/attachments/" + file.getId() + "/download").uploadedAt(file.getUploadedAt()).build()).toList() : null)
                .build();
    }


    public static TaskCommentResponseDto toDto(TaskComment c, FileStorageService fileStorageService) {

        ReplyCommentDto replyDto = null;

        if (c.getReplyTo() != null) {

            replyDto = ReplyCommentDto.builder()
                    .id(c.getReplyTo().getId())
                    .message(c.getReplyTo().getMessage())
                    .employeeName(
                            c.getReplyTo()
                                    .getEmployee()
                                    .getFirstName()
                    )
                    .build();
        }

        return TaskCommentResponseDto.builder()
                .id(c.getId())
                .message(c.getMessage())
                .messageFormat("MARKDOWN")
                .role(c.getRole())
                .type(c.getType().name())
                .createdAt(c.getCreatedAt())
                .taskId(c.getTask().getId())
                .receiverEmployeeId(c.getTask()
                        .getAssignedTo()
                        .getId())
                .employeeName(
                        c.getEmployee() != null
                                ? c.getEmployee().getFirstName() + " " + c.getEmployee().getLastName()
                                : null
                )
                .employeeId(
                        c.getEmployee() != null
                                ? c.getEmployee().getId()
                                : null
                )
                .replyTo(replyDto)
                .attachments(
                        c.getAttachments() != null
                                ? c.getAttachments().stream()
                                .map(a -> FileAttachmentDto.builder()
                                        .id(a.getId())
                                        .fileName(a.getFileName())
                                        .fileType(a.getFileType())
                                        .fileSize(a.getFileSize())
                                        .downloadUrl("/api/tasks/attachments/" + a.getId() + "/download")
                                        .module("TASK_COMMENT")
                                        .referenceId(c.getId())
                                        .uploadedAt(a.getUploadedAt())
                                        .build()
                                )
                                .toList()
                                : null
                )
                .build();
    }

=======
import com.hrms.hrm.model.Attendance;
import com.hrms.hrm.model.Department;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.Task;
import com.hrms.hrm.service.FileStorageService;

import lombok.RequiredArgsConstructor;

import com.hrms.hrm.model.Leave;
import com.hrms.hrm.model.Notification;
import com.hrms.hrm.model.EodReport;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

public class DtoMapper {

        /* ================= EMPLOYEE ================= */

        public static EmployeeResponseDto toDto(Employee employee) {
                return EmployeeResponseDto.builder()
                                .id(employee.getId())
                                .employeeId(employee.getEmployeeId())
                                .firstName(employee.getFirstName())
                                .lastName(employee.getLastName())
                                .email(employee.getEmail())
                                .phone(employee.getPhone())
                                .address(employee.getAddress())
                                .isActive(employee.getIsActive())
                                .avatar(
                                                employee.getAvatar() != null
                                                                ? employee.getAvatar()
                                                                : "https://d1ujpx8cjlbvx.cloudfront.net/defaults/avatar.png")
                                .designation(employee.getDesignation())
                                .joiningDate(employee.getJoiningDate())
                                .dateOfBirth(employee.getDateOfBirth())
                                .departmentName(
                                                employee.getDepartment() != null
                                                                ? employee.getDepartment().getName()
                                                                : "Not Assigned")
                                .build();
        }

        public static Employee toEntity(EmployeeRequestDto request) {
                return Employee.builder()
                                .employeeId(request.getEmployeeId())
                                .firstName(request.getFirstName())
                                .lastName(request.getLastName())
                                .email(request.getEmail())
                                .phone(request.getPhone())
                                .salary(request.getSalary())
                                .address(request.getAddress())
                                .designation(request.getDesignation())
                                .joiningDate(request.getJoiningDate())
                                .dateOfBirth(request.getDateOfBirth())
                                .build();
        }

        /* ================= DEPARTMENT ================= */

        public static DepartmentResponseDto toDto(Department department) {
                return DepartmentResponseDto.builder()
                                .id(department.getId())
                                .name(department.getName())
                                .build();
        }

        public static Department toEntity(DepartmentRequestDto request) {
                return Department.builder()
                                .name(request.getName())
                                .build();
        }

        /* ================= ATTENDANCE ================= */

        /* ================= ATTENDANCE ================= */

        public static AttendanceResponseDto toDto(Attendance attendance) {

                if (attendance == null)
                        return null;

                Instant checkIn = attendance.getCheckInTime();
                Instant checkOut = attendance.getCheckOutTime() != null
                                ? attendance.getCheckOutTime()
                                : Instant.now();

                long workedMinutes = 0;

                if (checkIn != null) {
                        workedMinutes = Duration.between(checkIn, checkOut).toMinutes();

                        if (attendance.getBreakMinutes() != null) {
                                workedMinutes -= attendance.getBreakMinutes();
                        }

                        if (workedMinutes < 0)
                                workedMinutes = 0;
                }

                String workedTimeFormatted = String.format("%02d:%02d", workedMinutes / 60, workedMinutes % 60);

                String checkInTime = checkIn != null
                                ? checkIn.atZone(ZoneId.systemDefault())
                                                .toLocalTime()
                                                .toString()
                                : null;

                String checkOutTime = attendance.getCheckOutTime() != null
                                ? attendance.getCheckOutTime()
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalTime()
                                                .toString()
                                : null;

                return AttendanceResponseDto.builder()
                                .id(attendance.getId())
                                .employeeId(attendance.getEmployee().getId())
                                .firstName(attendance.getEmployee().getFirstName())
                                .lastName(attendance.getEmployee().getLastName())
                                .employeeCode(attendance.getEmployee().getEmployeeId())
                                .date(attendance.getDate())

                                .checkInTime(checkInTime)
                                .checkOutTime(checkOutTime)

                                .attendanceStatus(
                                                attendance.getStatus() != null
                                                                ? attendance.getStatus().name()
                                                                : Attendance.AttendanceStatus.ONLINE.name())
                                .workedTime(workedTimeFormatted)
                                .workMode(
                                                attendance.getWorkMode() != null
                                                                ? attendance.getWorkMode().name()
                                                                : "OFFICE")
                                .build();
        }

        /* ================= TASK ================= */

        public static TaskResponseDto toDto(Task task, FileStorageService fileStorageService) {

                return TaskResponseDto.builder()
                                .id(task.getId())
                                .title(task.getTitle())
                                .description(task.getDescription())
                                .startDate(task.getStartDate())
                                .dueDate(task.getDueDate())
                                .priority(task.getPriority().name())
                                .status(task.getStatus().name())
                                .assignedToEmployeeId(task.getAssignedTo().getId())
                                .assignedToEmployeeName(task.getEmployeeName())
                                .employeeCode(task.getAssignedTo().getEmployeeId())
                                .attachments(
                                                task.getAttachments() != null
                                                                ? task.getAttachments().stream()
                                                                                .map(file -> FileAttachmentDto.builder()
                                                                                                .id(file.getId())
                                                                                                .fileName(file.getFileName())
                                                                                                .fileType(file.getFileType())
                                                                                                .fileSize(file.getFileSize())
                                                                                                .downloadUrl(fileStorageService
                                                                                                                .generatePresinedUrl(
                                                                                                                                file.getFileName()))
                                                                                                .uploadedAt(file.getUploadedAt())
                                                                                                .build())
                                                                                .toList()
                                                                : null)
                                .build();
        }

        /* ================= LEAVE (if you use LeaveServiceImpl) ================= */

        public static LeaveResponseDto toDto(Leave leave) {
                return LeaveResponseDto.builder()
                                .id(leave.getId())
                                .employeeId(leave.getEmployee().getId())
                                .employeeCode(leave.getEmployee().getEmployeeId())
                                .employeeName(leave.getEmployee().getFirstName() + " "
                                                + leave.getEmployee().getLastName())
                                .startDate(leave.getStartDate())
                                .endDate(leave.getEndDate())
                                .leaveType(leave.getLeaveType().name())
                                .status(leave.getStatus().name())
                                .reason(leave.getReason())
                                .days(leave.getDays())
                                .managerComment(leave.getManagerComment())
                                .appliedOn(leave.getAppliedOn())
                                .actionOn(leave.getActionOn())
                                .build();
        }

        public static NotificationResponseDto toDto(Notification n) {
                return NotificationResponseDto.builder()
                                .id(n.getId())
                                .title(n.getTitle())
                                .message(n.getMessage())
                                .type(n.getType().name())
                                .date(n.getDate())
                                .read(n.isRead())
                                .senderId(n.getSender().getId())
                                .receiverId(n.getReceiver().getId())
                                .senderName(n.getSender().getFirstName())
                                .receiverName(n.getReceiver().getFirstName())
                                .targetRole(n.getTargetRole().name())
                                .build();
        }

        public static EodResponseDto toDto(EodReport eod, FileStorageService fileStorageService) {

                return EodResponseDto.builder()
                                .id(eod.getId())
                                .employeeName(eod.getEmployeeName())
                                .employeeCode(eod.getEmployeeCode())
                                .employeeId(eod.getEmployeeId())
                                .date(eod.getDate())
                                .workSummary(eod.getWorkSummary())
                                .blockers(eod.getBlockers())
                                .status(eod.getStatus().name())

                                .attachments(
                                                eod.getAttachments() != null
                                                                ? eod.getAttachments().stream()
                                                                                .map(file -> FileAttachmentDto.builder()
                                                                                                .id(file.getId())
                                                                                                .fileName(file.getFileName())
                                                                                                .fileType(file.getFileType())
                                                                                                .fileSize(file.getFileSize())
                                                                                                .downloadUrl(
                                                                                                                fileStorageService
                                                                                                                                .generatePresinedUrl(
                                                                                                                                                file.getFileUrl()))
                                                                                                .uploadedAt(file.getUploadedAt())
                                                                                                .build())
                                                                                .toList()
                                                                : null)
                                .build();
        }
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

}
