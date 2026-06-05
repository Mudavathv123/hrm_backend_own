package com.hrms.hrm.service;

import com.hrms.hrm.dto.EodRequestDto;
import com.hrms.hrm.dto.EodResponseDto;

import java.util.List;
import java.util.UUID;

<<<<<<< HEAD
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.web.multipart.MultipartFile;

public interface EodReportService {

    EodResponseDto createEod(EodRequestDto request,  List<MultipartFile> attachments);

    EodResponseDto updateEod(UUID id, EodRequestDto request,  List<MultipartFile> attachments);

    List<EodResponseDto> getEmployeeEods(String employeeId);

    List<EodResponseDto> getAllEods();

    void deleteEod(UUID id);

    EodResponseDto updateStatus(UUID id, String status);

<<<<<<< HEAD
    ResponseEntity<Resource> downloadAttachment(UUID attachmentId);

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
