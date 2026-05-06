package com.hrms.hrm.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hrms.hrm.service.FileStorageService;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload.dir}")
    private String uploadDir;

//     @Value("${aws.use-s3:false}")
//     private boolean useS3;

    private final boolean useS3 = true;

    @Autowired(required = false)
    private S3Client s3Client;

    @Value("${aws.s3.bucket:}")
    private String bucketName;

    @Value("${aws.cloudfront.domain:}")
    private String cloudFrontDomain;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    public String uploadFile(MultipartFile file, String folder) {

        try {

            String originalName = file.getOriginalFilename();

            String cleanName = originalName
                    .replaceAll("\\s+", "_")
                    .replaceAll("[^a-zA-Z0-9._-]", "_");

            String fileName = System.currentTimeMillis() + "_" + cleanName;

//            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

            if (useS3 && s3Client != null) {
                return uploadToS3(file, fileName, folder);
            } else {
                return uploadToLocal(file, fileName);
            }

//            return uploadToS3(file, fileName, folder);

        } catch (Exception e) {
            log.error("File upload failed", e);
            throw new RuntimeException("File upload failed");
        }
    }

    private String uploadToLocal(MultipartFile file, String fileName) throws IOException {

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        Path targetLocation = uploadPath.resolve(fileName);
        Files.write(targetLocation, file.getBytes());

        return fileName;
    }

    private String uploadToS3(MultipartFile file, String fileName, String folder) throws IOException {

        String key = folder +"/" + fileName;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));

        return key;
    }

    @Override
    public String generatePresinedUrl(String storedValue) {

        if (storedValue == null || storedValue.isBlank()) {
            return null;
        }

        // Remove starting slash if present
        if (storedValue.startsWith("/")) {
            storedValue = storedValue.substring(1);
        }

        // If already a full URL, return it
        if (storedValue.startsWith("http://") || storedValue.startsWith("https://")) {
            return storedValue;
        }

        // Ensure cloudFrontDomain doesn't end with /
        String domain = cloudFrontDomain.endsWith("/")
                ? cloudFrontDomain.substring(0, cloudFrontDomain.length() - 1)
                : cloudFrontDomain;

        return domain + "/" + storedValue;
    }


    @Override
    public void deleteFile(String storedValue) {

        try {
            String key;

            if (storedValue.startsWith("http")) {
                key = storedValue.substring(storedValue.indexOf(".com/") + 5);
            } else {
                key = storedValue;
            }

            s3Client.deleteObject(builder ->
                    builder.bucket(bucketName).key(key)
            );

            log.info("Deleted file from S3: {}", key);

        } catch (Exception e) {
            log.error("Failed to delete file {}", storedValue, e);
        }
    }


    @Override
    public InputStream downloadFile(String key) {

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        return s3Client.getObject(request);
    }
}
