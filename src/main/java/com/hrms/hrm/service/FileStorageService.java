package com.hrms.hrm.service;

import org.springframework.web.multipart.MultipartFile;

<<<<<<< HEAD
import java.io.InputStream;

public interface FileStorageService {
    String uploadFile(MultipartFile file, String folder);
    String generatePresinedUrl(String fileUrl);
    void deleteFile(String fileUrl);
    InputStream downloadFile(String key);
=======
public interface FileStorageService {
    String uploadFile(MultipartFile file); 
    String generatePresinedUrl(String fileUrl);
    void deleteFile(String fileUrl);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
