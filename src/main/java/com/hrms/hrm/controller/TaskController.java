package com.hrms.hrm.controller;

import com.hrms.hrm.config.ApiResponse;
import com.hrms.hrm.dto.*;
import com.hrms.hrm.model.TaskComment;
import com.hrms.hrm.service.TaskService;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // CREATE TASK

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<TaskResponseDto>> createTask(
            @RequestPart("task") TaskRequestDto request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        request.setAttachments(attachments);

        return ResponseEntity.ok(
                ApiResponse.success(taskService.createTask(request),
                        "Task created successfully"));
    }

    @PutMapping(value = "/{taskId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<TaskResponseDto>> updateTask(
            @PathVariable UUID taskId,
            @RequestPart("task") TaskRequestDto request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        request.setAttachments(attachments);

        return ResponseEntity.ok(
                ApiResponse.success(taskService.updateTask(taskId, request),
                        "Task updated successfully"));
    }

    @PostMapping(value = "/{taskId}/status", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<TaskResponseDto>> updateTaskStatus(
            @PathVariable UUID taskId,
            @RequestPart("data") TaskStatusUpdateDto request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments)
           {

               request.setAttachments(attachments);

        return ResponseEntity.ok(
                ApiResponse.success(taskService.updateTaskStatus(taskId, request), "Task status updated successfully"));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable UUID taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Task deleted successfully"));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<TaskResponseDto>>> getTasksForEmployee(@PathVariable(name = "employeeId") UUID employeeId) {
        return ResponseEntity.ok(
                ApiResponse.success(taskService.getTasksForEmployee(employeeId),
                        "Employee tasks fetched successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponseDto>>> getAllTasks() {
        return ResponseEntity.ok(
                ApiResponse.success(taskService.getAllTasks(), "All tasks fetched successfully"));
    }

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable UUID attachmentId) {

        return taskService.downloadAttachment(attachmentId);
    }

    @GetMapping("/{taskId}/comments")
    public List<TaskCommentResponseDto> getComments(@PathVariable UUID taskId) {
        return taskService.getTaskComments(taskId);
    }

    @PostMapping(value = "/{taskId}/comments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<TaskCommentResponseDto>> addComment(
            @PathVariable UUID taskId,
            @RequestPart("data") TaskCommentRequestDto request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        taskService.addComment(taskId, request, attachments),
                        "Comment added successfully"
                )
        );
    }

    @PutMapping("/comments/{commentId}")
    public ResponseEntity<?> editComment(
            @PathVariable UUID commentId,
            @RequestBody Map<String, String> body
    ) {

        return ResponseEntity.ok(
                taskService.editComment(commentId, body.get("message"))
        );
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(
            @PathVariable UUID commentId
    ) {

        taskService.deleteComment(commentId);

        return ResponseEntity.ok("Deleted");
    }

    @PostMapping("/comments/{commentId}/reactions")
    public ResponseEntity<?> addReaction(
            @PathVariable UUID commentId,
            @RequestBody ReactionRequestDto request
    ) {

        return ResponseEntity.ok(
                taskService.addReaction(commentId, request)
        );
    }
}
