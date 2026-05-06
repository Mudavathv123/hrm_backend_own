package com.hrms.hrm.dto;

import jakarta.mail.Multipart;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskStatusUpdateDto {

    private String status;
    private LocalDate startDate;
    private String employeeName;
    private String comment;
    private List<MultipartFile> attachments;

}

