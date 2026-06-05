package com.hrms.hrm.service.impl;

<<<<<<< HEAD
import com.hrms.hrm.dto.*;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.*;
import com.hrms.hrm.repository.*;
=======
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
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.hrms.hrm.service.FileStorageService;
import com.hrms.hrm.service.NotificationService;
import com.hrms.hrm.service.TaskService;
import com.hrms.hrm.util.DtoMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

<<<<<<< HEAD
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
=======
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
<<<<<<< HEAD
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
=======
import java.util.UUID;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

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
<<<<<<< HEAD
        private final TaskCommentRepository taskCommentRepository;
        private final SimpMessagingTemplate messagingTemplate;

        private static final int MAX_COMMENT_LENGTH = 5000;
        private static final Pattern SCRIPT_TAG_PATTERN = Pattern.compile("(?is)<\\s*script[^>]*>.*?<\\s*/\\s*script\\s*>");
        private static final Pattern EVENT_HANDLER_PATTERN = Pattern.compile("(?i)\\s+on[a-z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)");
        private static final Pattern UNSAFE_HREF_PATTERN = Pattern.compile("(?i)href\\s*=\\s*(\"|')\\s*(javascript|data):[^\"']*(\"|')");
        private static final Set<String> ALLOWED_COMMENT_FORMATS = Set.of("PLAIN_TEXT", "MARKDOWN", "HTML");
        private final CommentReactionRepository commentReactionRepository;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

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
<<<<<<< HEAD
                                .projectName(request.getProjectName())
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                                .build();

                Task savedTask = taskRepository.save(task);

                // Handle file attachments
                if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                        for (MultipartFile file : request.getAttachments()) {
<<<<<<< HEAD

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
=======
                                try {
                                        String fileUrl = fileStorageService.uploadFile(file);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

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
<<<<<<< HEAD
                                                .clickAction("/tasks")
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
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

<<<<<<< HEAD
                if (request.getProjectName() != null) {
                        task.setProjectName(request.getProjectName());
                }

                // Add new attachments if provided
                if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                        for (MultipartFile file : request.getAttachments()) {
                                
                                try {
                                        String fileUrl = fileStorageService.uploadFile(file, "tasks");
=======
                // Add new attachments if provided
                if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                        for (MultipartFile file : request.getAttachments()) {
                                try {
                                        String fileUrl = fileStorageService.uploadFile(file);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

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
<<<<<<< HEAD
                                                .senderId(senderId)
                                                .receiverId(updated.getAssignedTo().getId())
                                                .targetRole("ROLE_EMPLOYEE")
                                                .clickAction("/tasks")
=======
                                                .senderId(senderId) // NULL if ADMIN
                                                .receiverId(updated.getAssignedTo().getId())
                                                .targetRole("ROLE_EMPLOYEE")
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                                                .build());

                log.info("Task updated by {} - TaskID: {}", senderName, updated.getId());

                return DtoMapper.toDto(updated, fileStorageService);
        }

<<<<<<< HEAD

//        @Override
//        public TaskResponseDto updateTaskStatus(UUID taskId, TaskStatusUpdateDto request) {
//
//                Task task = taskRepository.findById(taskId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
//
//                // Logged-in user
//                String email = SecurityContextHolder.getContext().getAuthentication().getName();
//
//                User user = userRepository.findByEmail(email)
//                        .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));
//
//                Employee employee = getLoggedInEmployee().orElse(null);
//
//                boolean isEmployee = user.getRole() == User.Role.ROLE_EMPLOYEE;
//
//                // 1. Update Status
//                if (request.getStatus() != null) {
//                        task.setStatus(Task.TaskStatus.valueOf(request.getStatus().toUpperCase()));
//                }
//
//                // 2. Save Comment
//                TaskComment savedComment = null;
//
//                if (request.getComment() != null && !request.getComment().isEmpty()) {
//
//                        TaskComment comment = TaskComment.builder()
//                                .message(request.getComment())
//                                .createdAt(Instant.now())
//                                .task(task)
//                                .employee(employee)
//                                .role(user.getRole().name())
//                                .type(isEmployee ? TaskComment.CommentType.UPDATE : TaskComment.CommentType.FEEDBACK)
//                                .build();
//
//                        savedComment = taskCommentRepository.save(comment);
//                }
//
//                // 3. Upload Attachments
//                if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
//
//                        for (MultipartFile file : request.getAttachments()) {
//                                try {
//                                        String fileUrl = fileStorageService.uploadFile(file, "task-comments");
//
//                                        FileAttachment attachment = FileAttachment.builder()
//                                                .fileName(file.getOriginalFilename())
//                                                .fileType(file.getContentType())
//                                                .fileSize(file.getSize())
//                                                .fileUrl(fileUrl)
//                                                .uploadedAt(Instant.now())
//                                                .task(task)
//                                                .comment(savedComment)
//                                                .build();
//
//                                        fileAttachmentRepository.save(attachment);
//
//                                } catch (Exception e) {
//                                        log.error("Failed to upload file {}: {}", file.getOriginalFilename(), e.getMessage());
//                                }
//                        }
//                }
//
//                Task updated = taskRepository.save(task);
//
//                // 4. Smart Notifications (UPDATED)
//                if (isEmployee) {
//
//                        // Employee → notify Admin/Team Leader
//                        List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);
//
//                        admins.forEach(admin -> notificationService.sendNotification(
//                                NotificationRequestDto.builder()
//                                        .type(String.valueOf(Notification.NotificationType.TASK))
//                                        .title("Employee Update")
//                                        .date(LocalDate.now())
//                                        .message("Employee added update/comment on task: " + task.getTitle())
//                                        .senderId(employee != null ? employee.getId() : null)
//                                        .receiverId(admin.getEmployee() != null ? admin.getEmployee().getId() : null)
//                                        .targetRole("ROLE_ADMIN")
//                                        .clickAction("/tasks")
//                                        .build()));
//
//                } else {
//
//                        // Team Leader → notify Employee
//                        notificationService.sendNotification(
//                                NotificationRequestDto.builder()
//                                        .type(String.valueOf(Notification.NotificationType.TASK))
//                                        .title("Task Feedback")
//                                        .date(LocalDate.now())
//                                        .message("Team leader gave feedback on your task: " + task.getTitle())
//                                        .senderId(employee != null ? employee.getId() : null)
//                                        .receiverId(task.getAssignedTo().getId())
//                                        .targetRole("ROLE_EMPLOYEE")
//                                        .clickAction("/tasks")
//                                        .build());
//                }
//
//                log.info("Task discussion updated by {} - TaskID: {}", user.getRole(), task.getId());
//
//                return DtoMapper.toDto(updated, fileStorageService);
//        }


=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        @Override
        public TaskResponseDto updateTaskStatus(UUID taskId, TaskStatusUpdateDto request) {

                Task task = taskRepository.findById(taskId)
<<<<<<< HEAD
                        .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

                String email = SecurityContextHolder.getContext().getAuthentication().getName();

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));

                Employee employee = getLoggedInEmployee().orElse(null);

                boolean isEmployee = user.getRole() == User.Role.ROLE_EMPLOYEE;

                // 1. STATUS UPDATE
                if (request.getStatus() != null) {
                        task.setStatus(Task.TaskStatus.valueOf(request.getStatus().toUpperCase()));
                }

                boolean hasComment =
                        request.getComment() != null && !request.getComment().trim().isEmpty();
                boolean hasAttachments =
                        request.getAttachments() != null
                                && request.getAttachments().stream().anyMatch(file -> file != null && !file.isEmpty());

                // 2. COMMENT SAVE
                TaskComment savedComment = null;

                if (hasComment || hasAttachments) {

                        TaskComment replyTo = null;

                        if (request.getReplyToId() != null) {

                                replyTo = taskCommentRepository
                                        .findById(request.getReplyToId())
                                        .orElse(null);
                        }

                        TaskComment comment = TaskComment.builder()
                                .message(hasComment ? request.getComment().trim() : "")
                                .createdAt(Instant.now())
                                .task(task)
                                .employee(employee)
                                .role(user.getRole().name())
                                .replyTo(replyTo)
                                .type(isEmployee
                                        ? TaskComment.CommentType.UPDATE
                                        : TaskComment.CommentType.FEEDBACK)
                                .build();

                        savedComment = taskCommentRepository.save(comment);
                }

                // 3. ATTACHMENTS
                if (hasAttachments && savedComment != null) {
                        for (MultipartFile file : request.getAttachments()) {
                                if (file == null || file.isEmpty()) {
                                        continue;
                                }

                                try {
                                        String fileUrl = fileStorageService.uploadFile(file, "task-comments");

                                        FileAttachment attachment = FileAttachment.builder()
                                                .fileName(file.getOriginalFilename())
                                                .fileType(file.getContentType())
                                                .fileSize(file.getSize())
                                                .fileUrl(fileUrl)
                                                .uploadedAt(Instant.now())
                                                .comment(savedComment)
                                                .build();

                                        fileAttachmentRepository.save(attachment);

                                } catch (Exception e) {
                                        log.error("Failed to upload file {}", file.getOriginalFilename());
                                }
                        }
                }

                if (savedComment != null) {
                        TaskComment refreshedComment =
                                taskCommentRepository.findById(savedComment.getId())
                                        .orElseThrow();

                        TaskCommentResponseDto dto =
                                enrichCommentDto(refreshedComment);

                        messagingTemplate.convertAndSend(
                                "/topic/task/" + taskId + "/comments",
                                dto
                        );

                        messagingTemplate.convertAndSend(
                                "/topic/tasks/comments",
                                dto
                        );
                }

                Task updated = taskRepository.save(task);

                // REAL-TIME STATUS UPDATE
                messagingTemplate.convertAndSend(
                        "/topic/task/" + taskId + "/status",
                        TaskStatusUpdateDto.builder()
                                .status(updated.getStatus().name())
                                .build()
                );

                // NOTIFICATIONS + WEBSOCKET
                if (isEmployee) {

                        List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);

                        admins.forEach(admin -> {

                                notificationService.sendNotification(
                                        NotificationRequestDto.builder()
                                        .type(String.valueOf(Notification.NotificationType.TASK))
                                        .title("Employee Update")
                                        .date(LocalDate.now())
                                        .message("Employee added update/comment on task: " + task.getTitle())
                                        .senderId(employee != null ? employee.getId() : null)
                                        .receiverId(admin.getEmployee() != null ? admin.getEmployee().getId() : null)
                                        .targetRole("ROLE_ADMIN")
                                        .clickAction("/tasks")
                                        .build());

                                messagingTemplate.convertAndSendToUser(
                                        admin.getEmail(),
                                        "/queue/notifications",
                                        "Employee updated task: " + task.getTitle()
                                );
                        });

                } else {

                        messagingTemplate.convertAndSendToUser(
                                task.getAssignedTo().getEmail(),
                                "/queue/notifications",
                                "Task feedback received: " + task.getTitle()
                        );
                }

                log.info("Task discussion updated by {}", user.getRole());
=======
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
                                                        .senderId(senderId) // null for ADMIN
                                                        .receiverId(employee.getId())
                                                        .targetRole("ROLE_EMPLOYEE")
                                                        .build());
                }

                log.info("Task status updated by {} - TaskID: {}, Status: {}",
                                senderName, task.getId(), updated.getStatus());
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                return DtoMapper.toDto(updated, fileStorageService);
        }

<<<<<<< HEAD


        public List<TaskCommentResponseDto> getTaskComments(UUID taskId) {
                return taskCommentRepository
                        .findByTaskIdOrderByCreatedAtAsc(taskId)
                        .stream()
                        .map(this::enrichCommentDto)
                        .toList();
        }

        @Override
        public TaskCommentResponseDto addComment(UUID taskId, TaskCommentRequestDto request, List<MultipartFile> attachments) {
                Task task = taskRepository.findById(taskId)
                        .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

                String email = SecurityContextHolder.getContext().getAuthentication().getName();

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));

                Employee employee = getLoggedInEmployee().orElse(null);
                boolean isEmployee = user.getRole() == User.Role.ROLE_EMPLOYEE;

                String message = normalizeCommentMessage(request);
                boolean hasAttachments =
                        attachments != null && attachments.stream().anyMatch(file -> file != null && !file.isEmpty());

                if (message.isEmpty() && !hasAttachments) {
                        throw new RuntimeException("Message or attachment is required");
                }

                TaskComment replyTo = null;
                if (request != null && request.getReplyToId() != null) {
                        replyTo = taskCommentRepository.findById(request.getReplyToId()).orElse(null);
                }

                TaskComment savedComment = taskCommentRepository.save(
                        TaskComment.builder()
                                .message(message)
                                .createdAt(Instant.now())
                                .task(task)
                                .employee(employee)
                                .role(user.getRole().name())
                                .replyTo(replyTo)
                                .type(isEmployee
                                        ? TaskComment.CommentType.UPDATE
                                        : TaskComment.CommentType.FEEDBACK)
                                .build()
                );

                if (hasAttachments) {
                        for (MultipartFile file : attachments) {
                                if (file == null || file.isEmpty()) {
                                        continue;
                                }

                                try {
                                        String fileUrl = fileStorageService.uploadFile(file, "task-comments");

                                        FileAttachment attachment = FileAttachment.builder()
                                                .fileName(file.getOriginalFilename())
                                                .fileType(file.getContentType())
                                                .fileSize(file.getSize())
                                                .fileUrl(fileUrl)
                                                .uploadedAt(Instant.now())
                                                .comment(savedComment)
                                                .build();

                                        fileAttachmentRepository.save(attachment);
                                } catch (Exception e) {
                                        log.error("Failed to upload file {}", file.getOriginalFilename());
                                }
                        }
                }

                TaskComment refreshedComment = taskCommentRepository.findById(savedComment.getId()).orElseThrow();
                TaskCommentResponseDto dto = enrichCommentDto(refreshedComment);

                messagingTemplate.convertAndSend("/topic/task/" + taskId + "/comments", dto);
                messagingTemplate.convertAndSend("/topic/tasks/comments", dto);

                if (isEmployee) {
                        List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);

                        admins.forEach(admin -> {
                                notificationService.sendNotification(
                                        NotificationRequestDto.builder()
                                                .type(String.valueOf(Notification.NotificationType.TASK))
                                                .title("Employee Update")
                                                .date(LocalDate.now())
                                                .message("Employee added update/comment on task: " + task.getTitle())
                                                .senderId(employee != null ? employee.getId() : null)
                                                .receiverId(admin.getEmployee() != null ? admin.getEmployee().getId() : null)
                                                .targetRole("ROLE_ADMIN")
                                                .clickAction("/tasks")
                                                .build());

                                messagingTemplate.convertAndSendToUser(
                                        admin.getEmail(),
                                        "/queue/notifications",
                                        "Employee updated task: " + task.getTitle()
                                );
                        });
                } else {
                        messagingTemplate.convertAndSendToUser(
                                task.getAssignedTo().getEmail(),
                                "/queue/notifications",
                                "Task feedback received: " + task.getTitle()
                        );
                }

                return dto;
        }

        private String normalizeCommentMessage(String message) {
                if (message == null) {
                        return "";
                }

                String normalized = message
                        .replace("\r\n", "\n")
                        .replace('\r', '\n')
                        .trim();

                if (normalized.length() > MAX_COMMENT_LENGTH) {
                        throw new IllegalArgumentException("Comment cannot exceed " + MAX_COMMENT_LENGTH + " characters");
                }

                return normalized;
        }

        private String normalizeCommentMessage(TaskCommentRequestDto request) {
                String message = request != null ? request.getMessage() : null;
                String format = request != null && request.getMessageFormat() != null
                        ? request.getMessageFormat().trim().toUpperCase()
                        : "PLAIN_TEXT";

                if (!ALLOWED_COMMENT_FORMATS.contains(format)) {
                        throw new IllegalArgumentException("Invalid comment format");
                }

                String normalized = normalizeCommentMessage(message);

                if ("HTML".equals(format)) {
                        normalized = SCRIPT_TAG_PATTERN.matcher(normalized).replaceAll("");
                        normalized = EVENT_HANDLER_PATTERN.matcher(normalized).replaceAll("");
                        normalized = UNSAFE_HREF_PATTERN.matcher(normalized).replaceAll("href=\"#\"");
                }

                return normalized;
        }


=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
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
<<<<<<< HEAD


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



        @Override
        public TaskCommentResponseDto editComment(UUID commentId, TaskCommentRequestDto request) {

                TaskComment comment = taskCommentRepository.findById(commentId)
                        .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

                String email = SecurityContextHolder.getContext().getAuthentication().getName();

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Employee employee = getLoggedInEmployee().orElse(null);

                // allow only own comment
                if (comment.getEmployee() == null ||
                        !comment.getEmployee().getId().equals(employee.getId())) {

                        throw new RuntimeException("You can edit only your own comments");
                }

                String normalizedMessage = normalizeCommentMessage(request);
                if (normalizedMessage.isEmpty()) {
                        throw new IllegalArgumentException("Message is required");
                }

                comment.setMessage(normalizedMessage);
                comment.setEdited(true);
                comment.setUpdatedAt(Instant.now());

                TaskComment updated = taskCommentRepository.save(comment);

                TaskCommentResponseDto dto =
                        enrichCommentDto(updated);

                messagingTemplate.convertAndSend(
                        "/topic/task/" + comment.getTask().getId() + "/comment-edit",
                        dto
                );

                return dto;
        }



        @Override
        public void deleteComment(UUID commentId) {

                TaskComment comment = taskCommentRepository.findById(commentId)
                        .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

                String email = SecurityContextHolder.getContext().getAuthentication().getName();

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Employee employee = getLoggedInEmployee().orElse(null);

                if (comment.getEmployee() == null ||
                        !comment.getEmployee().getId().equals(employee.getId())) {

                        throw new RuntimeException("You can delete only your own comments");
                }

                UUID taskId = comment.getTask().getId();

                taskCommentRepository.delete(comment);

                messagingTemplate.convertAndSend(
                        "/topic/task/" + taskId + "/comment-delete",
                        commentId.toString()
                );
        }


        @Override
        public ReactionDto addReaction(
                UUID commentId,
                ReactionRequestDto request
        ) {

                TaskComment comment = taskCommentRepository
                        .findById(commentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Comment not found"));

                Employee employee = getLoggedInEmployee()
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Employee not found"));

                CommentReaction reaction = CommentReaction.builder()
                        .emoji(request.getEmoji())
                        .comment(comment)
                        .employee(employee)
                        .build();

                CommentReaction saved =
                        commentReactionRepository.save(reaction);

                ReactionDto responseDto =
                        ReactionDto.builder()
                                .id(saved.getId())
                                .emoji(saved.getEmoji())
                                .employeeId(employee.getId())
                                .employeeName(employee.getFirstName())
                                .commentId(comment.getId())
                                .taskId(comment.getTask().getId())
                                .build();

                messagingTemplate.convertAndSend(
                        "/topic/task/" + comment.getTask().getId() + "/reaction",
                        responseDto
                );

                messagingTemplate.convertAndSend(
                        "/topic/tasks/reactions",
                        responseDto
                );

                return responseDto;
        }

        private TaskCommentResponseDto enrichCommentDto(TaskComment comment) {
                TaskCommentResponseDto dto = DtoMapper.toDto(comment, fileStorageService);

                List<ReactionDto> reactions = commentReactionRepository.findAll().stream()
                        .filter(reaction -> reaction.getComment() != null
                                && reaction.getComment().getId().equals(comment.getId()))
                        .map(reaction -> ReactionDto.builder()
                                .id(reaction.getId())
                                .commentId(comment.getId())
                                .taskId(comment.getTask().getId())
                                .employeeId(reaction.getEmployee() != null ? reaction.getEmployee().getId() : null)
                                .employeeName(reaction.getEmployee() != null ? reaction.getEmployee().getFirstName() : null)
                                .emoji(reaction.getEmoji())
                                .build())
                        .collect(Collectors.toList());

                dto.setSeen(Boolean.TRUE.equals(comment.getSeen()));
                dto.setEdited(Boolean.TRUE.equals(comment.getEdited()));
                dto.setReactions(reactions);

                return dto;
        }
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
