package com.hrms.hrm.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface FileStorageService {
    String uploadFile(MultipartFile file, String folder);
    String generatePresinedUrl(String fileUrl);
    void deleteFile(String fileUrl);
    InputStream downloadFile(String key);
}
