package com.hrms.hrm.service.impl;

import java.io.IOException;
<<<<<<< HEAD
import java.io.InputStream;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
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
<<<<<<< HEAD
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload.dir}")
    private String uploadDir;

<<<<<<< HEAD
//     @Value("${aws.use-s3:false}")
//     private boolean useS3;
=======
    // @Value("${aws.use-s3:false}")
    // private boolean useS3;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

    private final boolean useS3 = true;

    @Autowired(required = false)
    private S3Client s3Client;

    @Value("${aws.s3.bucket:}")
    private String bucketName;

<<<<<<< HEAD
    @Value("${aws.cloudfront.domain:}")
    private String cloudFrontDomain;

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
<<<<<<< HEAD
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
=======
    public String uploadFile(MultipartFile file) {

        try {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

            // if (useS3) {
            // return uploadToS3(file, fileName);
            // } else {
            // return uploadToLocal(file, fileName);
            // }

            return uploadToS3(file, fileName);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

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

<<<<<<< HEAD
    private String uploadToS3(MultipartFile file, String fileName, String folder) throws IOException {

        String key = folder +"/" + fileName;
=======
    private String uploadToS3(MultipartFile file, String fileName) throws IOException {

        String key = "tasks/" + fileName;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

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

<<<<<<< HEAD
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


=======
        // if (useS3) {
        // // For public bucket:
        // return "https://" + bucketName + ".s3.amazonaws.com/" + storedValue;

        // // For private bucket → implement presigned URL here later
        // } else {
        // return baseUrl + "/api/files/" + storedValue;
        // }

        return "https://" + bucketName + ".s3.amazonaws.com/" + storedValue;
    }

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @Override
    public void deleteFile(String storedValue) {

        try {
<<<<<<< HEAD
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

=======
            // if (useS3) {
            // s3Client.deleteObject(builder ->
            // builder.bucket(bucketName).key(storedValue));
            // } else {
            // Path filePath = Paths.get(uploadDir).resolve(storedValue).normalize();
            // Files.deleteIfExists(filePath);
            // }

            s3Client.deleteObject(builder -> builder.bucket(bucketName).key(storedValue));
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        } catch (Exception e) {
            log.error("Failed to delete file {}", storedValue, e);
        }
    }
<<<<<<< HEAD


    @Override
    public InputStream downloadFile(String key) {

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        return s3Client.getObject(request);
    }
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
