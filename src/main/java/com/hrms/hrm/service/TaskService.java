package com.hrms.hrm.service;

<<<<<<< HEAD
import com.hrms.hrm.dto.*;
import com.hrms.hrm.model.TaskComment;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
=======
import com.hrms.hrm.dto.TaskRequestDto;
import com.hrms.hrm.dto.TaskResponseDto;
import com.hrms.hrm.dto.TaskStatusUpdateDto;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import java.util.List;
import java.util.UUID;

public interface TaskService {

    List<TaskResponseDto> getAllTasks();

    List<TaskResponseDto> getTasksForEmployee(UUID employeeId);

    TaskResponseDto createTask(TaskRequestDto request);

    TaskResponseDto updateTask(UUID taskId, TaskRequestDto request);

    TaskResponseDto updateTaskStatus(UUID taskId, TaskStatusUpdateDto request);

    void deleteTask(UUID taskId);

<<<<<<< HEAD
    ResponseEntity<Resource> downloadAttachment(UUID attachmentId);

    List<TaskCommentResponseDto> getTaskComments(UUID taskId);

    TaskCommentResponseDto addComment(UUID taskId, TaskCommentRequestDto request, List<org.springframework.web.multipart.MultipartFile> attachments);

    TaskCommentResponseDto editComment(UUID commentId, TaskCommentRequestDto request);

    void deleteComment(UUID commentId);

    ReactionDto addReaction(UUID commentId, ReactionRequestDto request);

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
