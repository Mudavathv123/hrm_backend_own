package com.hrms.hrm.service.impl;

import com.hrms.hrm.dto.FileAttachmentDto;
import com.hrms.hrm.dto.NotificationRequestDto;
import com.hrms.hrm.dto.TaskRequestDto;
import com.hrms.hrm.dto.TaskResponseDto;
import com.hrms.hrm.dto.TaskStatusUpdateDto;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.FileAttachment;
import com.hrms.hrm.model.Notification;
import com.hrms.hrm.model.Task;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.FileAttachmentRepository;
import com.hrms.hrm.repository.TaskRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.FileStorageService;
import com.hrms.hrm.service.NotificationService;
import com.hrms.hrm.service.TaskService;
import com.hrms.hrm.util.DtoMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

        private final TaskRepository taskRepository;
        private final EmployeeRepository employeeRepository;
        private final UserRepository userRepository;
        private final NotificationService notificationService;
        private final FileStorageService fileStorageService;
        private final FileAttachmentRepository fileAttachmentRepository;

        private Optional<Employee> getLoggedInEmployee() {
                String email = SecurityContextHolder.getContext().getAuthentication().getName();
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));

                if (user.getEmployee() == null) {
                        log.warn("Logged-in user {} has no employee mapping", user.getEmail());
                        throw new ResourceNotFoundException("Employee not found for logged-in user");
                }

                return Optional.ofNullable(user.getEmployee());
        }

        @Override
        public TaskResponseDto createTask(TaskRequestDto request) {

                Employee assignedEmployee = employeeRepository
                                .findById(UUID.fromString(request.getAssignedToEmployeeId()))
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Employee not found with id: " + request.getAssignedToEmployeeId()));

                Optional<Employee> senderOpt = getLoggedInEmployee();

                String senderName;
                UUID senderId = null;

                if (senderOpt.isPresent()) {
                        Employee sender = senderOpt.get();
                        senderName = sender.getFirstName();
                        senderId = sender.getId();
                } else {
                        senderName = "Admin";
                }

                Task task = Task.builder()
                                .title(request.getTitle())
                                .description(request.getDescription())
                                .startDate(LocalDate.now())
                                .dueDate(request.getDueDate())
                                .priority(Task.TaskPriority.valueOf(request.getPriority().toUpperCase()))
                                .status(Task.TaskStatus.TODO)
                                .assignedTo(assignedEmployee)
                                .employeeName(assignedEmployee.getFirstName() + " " + assignedEmployee.getLastName())
                                .projectName(request.getProjectName())
                                .build();

                Task savedTask = taskRepository.save(task);

                // Handle file attachments
                if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                        for (MultipartFile file : request.getAttachments()) {

                                String contentType = file.getContentType();

                                if (!List.of(
                                                "application/pdf",
                                                "image/png",
                                                "image/jpeg",
                                                "application/zip",
                                                "application/x-zip-compressed",
                                                "text/plain",
                                                "text/csv",
                                                "application/vnd.ms-excel",
                                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                                                .contains(contentType)) {

                                        throw new RuntimeException("Unsupported file type: " + contentType);
                                }

                                try {
                                        String fileUrl = fileStorageService.uploadFile(file, "tasks");

                                        FileAttachment attachment = FileAttachment.builder()
                                                        .fileName(file.getOriginalFilename())
                                                        .fileType(file.getContentType())
                                                        .fileSize(file.getSize())
                                                        .fileUrl(fileUrl)
                                                        .uploadedAt(Instant.now())
                                                        .task(savedTask)
                                                        .build();

                                        fileAttachmentRepository.save(attachment);

                                } catch (Exception e) {
                                        log.error("Failed to upload file {}: {}", file.getOriginalFilename(),
                                                        e.getMessage());
                                }
                        }
                }

                notificationService.sendNotification(
                                NotificationRequestDto.builder()
                                                .type(String.valueOf(Notification.NotificationType.TASK))
                                                .title("New Task Assigned")
                                                .date(LocalDate.now())
                                                .message("A new task '" + task.getTitle()
                                                                + "' has been assigned to you by " + senderName)
                                                .senderId(senderId)
                                                .receiverId(assignedEmployee.getId())
                                                .targetRole("ROLE_EMPLOYEE")
                                                .clickAction("/tasks")
                                                .build());

                log.info("Task created by {} and assigned to {}", senderName, assignedEmployee.getId());

                return DtoMapper.toDto(savedTask, fileStorageService);
        }

        @Override
        public TaskResponseDto updateTask(UUID taskId, TaskRequestDto request) {

                Task task = taskRepository.findById(taskId)
                                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

                // Logged-in user
                String email = SecurityContextHolder.getContext()
                                .getAuthentication()
                                .getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));

                Optional<Employee> senderOpt = getLoggedInEmployee();

                String senderName;
                UUID senderId = null;

                if (senderOpt.isPresent()) {
                        senderName = senderOpt.get().getFirstName();
                        senderId = senderOpt.get().getId();
                } else {
                        senderName = "Admin";
                }

                if (request.getTitle() != null)
                        task.setTitle(request.getTitle());

                if (request.getDescription() != null)
                        task.setDescription(request.getDescription());

                if (request.getStartDate() != null)
                        task.setStartDate(request.getStartDate());

                if (request.getDueDate() != null)
                        task.setDueDate(request.getDueDate());

                if (request.getPriority() != null)
                        task.setPriority(Task.TaskPriority.valueOf(request.getPriority().toUpperCase()));
                if (request.getAssignedToEmployeeId() != null) {

                        Employee employee = employeeRepository
                                        .findById(UUID.fromString(request.getAssignedToEmployeeId()))
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Employee not found with id: "
                                                                        + request.getAssignedToEmployeeId()));

                        task.setAssignedTo(employee);
                        task.setEmployeeName(employee.getFirstName() + " " + employee.getLastName());
                }

                if (request.getProjectName() != null) {
                        task.setProjectName(request.getProjectName());
                }

                // Add new attachments if provided
                if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                        for (MultipartFile file : request.getAttachments()) {
                                
                                try {
                                        String fileUrl = fileStorageService.uploadFile(file, "tasks");

                                        FileAttachment attachment = FileAttachment.builder()
                                                        .fileName(file.getOriginalFilename())
                                                        .fileType(file.getContentType())
                                                        .fileSize(file.getSize())
                                                        .fileUrl(fileUrl)
                                                        .uploadedAt(Instant.now())
                                                        .task(task)
                                                        .build();

                                        fileAttachmentRepository.save(attachment);

                                } catch (Exception e) {
                                        log.error("Failed to upload file {}: {}", file.getOriginalFilename(),
                                                        e.getMessage());
                                }
                        }
                }

                Task updated = taskRepository.save(task);

                notificationService.sendNotification(
                                NotificationRequestDto.builder()
                                                .type(String.valueOf(Notification.NotificationType.TASK))
                                                .title("Task Updated")
                                                .date(LocalDate.now())
                                                .message("Your task '" + updated.getTitle()
                                                                + "' has been updated by " + senderName)
                                                .senderId(senderId)
                                                .receiverId(updated.getAssignedTo().getId())
                                                .targetRole("ROLE_EMPLOYEE")
                                                .clickAction("/tasks")
                                                .build());

                log.info("Task updated by {} - TaskID: {}", senderName, updated.getId());

                return DtoMapper.toDto(updated, fileStorageService);
        }

        @Override
        public TaskResponseDto updateTaskStatus(UUID taskId, TaskStatusUpdateDto request) {

                Task task = taskRepository.findById(taskId)
                                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

                // Update task status
                task.setStatus(Task.TaskStatus.valueOf(request.getStatus().toUpperCase()));
                Task updated = taskRepository.save(task);

                // Logged-in user
                String email = SecurityContextHolder.getContext()
                                .getAuthentication()
                                .getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));

                Optional<Employee> senderOpt = getLoggedInEmployee();

                String senderName;
                final UUID senderId;

                if (senderOpt.isPresent()) {
                        senderName = senderOpt.get().getFirstName();
                        senderId = senderOpt.get().getId();
                } else {
                        senderName = "Admin";
                        senderId = null;
                }

                if (user.getRole() == User.Role.ROLE_EMPLOYEE) {

                        List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);

                        admins.forEach(admin -> notificationService.sendNotification(
                                        NotificationRequestDto.builder()
                                                        .type(String.valueOf(Notification.NotificationType.TASK))
                                                        .title("Task Status Updated")
                                                        .date(LocalDate.now())
                                                        .message("Task '" + task.getTitle()
                                                                        + "' updated to " + updated.getStatus()
                                                                        + " by " + senderName)
                                                        .senderId(senderId)
                                                        .receiverId(
                                                                        admin.getEmployee() != null
                                                                                        ? admin.getEmployee().getId()
                                                                                        : null)
                                                        .targetRole("ROLE_ADMIN")
                                                        .clickAction("/tasks")
                                                        .build()));

                } else {

                        Employee employee = task.getAssignedTo();

                        notificationService.sendNotification(
                                        NotificationRequestDto.builder()
                                                        .type(String.valueOf(Notification.NotificationType.TASK))
                                                        .title("Task Status Updated")
                                                        .date(LocalDate.now())
                                                        .message("Your task '" + task.getTitle()
                                                                        + "' updated to " + updated.getStatus()
                                                                        + " by " + senderName)
                                                        .senderId(senderId)
                                                        .receiverId(employee.getId())
                                                        .targetRole("ROLE_EMPLOYEE")
                                                        .clickAction("/tasks")
                                                        .build());
                }

                log.info("Task status updated by {} - TaskID: {}, Status: {}",
                                senderName, task.getId(), updated.getStatus());

                return DtoMapper.toDto(updated, fileStorageService);
        }

        @Override
        public void deleteTask(UUID taskId) {
                Task task = taskRepository.findById(taskId)
                                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

                taskRepository.delete(task);
                log.info("Task deleted - TaskID: {}", taskId);
        }

        @Override
        public List<TaskResponseDto> getTasksForEmployee(UUID employeeId) {
                return taskRepository
                                .findByAssignedToId(employeeId, Sort.by(Sort.Direction.DESC, "startDate"))
                                .stream()
                                .map(task -> DtoMapper.toDto(task, fileStorageService))
                                .toList();
        }

        @Override
        public List<TaskResponseDto> getAllTasks() {
                return taskRepository
                                .findAll(Sort.by(Sort.Direction.DESC, "startDate"))
                                .stream()
                                .map(task -> DtoMapper.toDto(task, fileStorageService))
                                .toList();
        }


        @Override
        public ResponseEntity<Resource> downloadAttachment(UUID attachmentId) {

                FileAttachment attachment = fileAttachmentRepository.findById(attachmentId)
                        .orElseThrow(() -> new RuntimeException("Attachment not found"));

                InputStream inputStream = fileStorageService.downloadFile(attachment.getFileUrl());

                InputStreamResource resource = new InputStreamResource(inputStream);

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + attachment.getFileName() + "\"")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(resource);
        }
}
