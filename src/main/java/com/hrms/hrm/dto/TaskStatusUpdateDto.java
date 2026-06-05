package com.hrms.hrm.dto;

<<<<<<< HEAD
import jakarta.mail.Multipart;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
<<<<<<< HEAD
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
=======

import java.time.LocalDate;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskStatusUpdateDto {

    private String status;
    private LocalDate startDate;
    private String employeeName;
<<<<<<< HEAD
    private String comment;

    private UUID replyToId;
    private List<MultipartFile> attachments;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

}

