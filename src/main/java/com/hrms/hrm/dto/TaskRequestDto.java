package com.hrms.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
<<<<<<< HEAD
=======
import java.util.UUID;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskRequestDto {

    private String title;
    private String description;
    private LocalDate dueDate;
    private String priority;
    private String assignedToEmployeeId;
    private LocalDate startDate;
<<<<<<< HEAD
    private String projectName;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    private List<MultipartFile> attachments;

}
