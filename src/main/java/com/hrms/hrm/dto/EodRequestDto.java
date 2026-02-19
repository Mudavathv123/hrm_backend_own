package com.hrms.hrm.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EodRequestDto {

    private String employeeCode;
    private LocalDate date;
    private String workSummary;
    private String blockers;
    private String employeeId;
    private String status;  

    private List<MultipartFile> attachments;
}

