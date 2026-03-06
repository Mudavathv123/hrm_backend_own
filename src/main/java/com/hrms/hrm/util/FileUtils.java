package com.hrms.hrm.util;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;

public class FileUtils {

    public static MultipartFile convertToMultipartFile(File file) {

        try {

            FileInputStream input = new FileInputStream(file);

            return new MockMultipartFile(
                    file.getName(),
                    file.getName(),
                    "application/pdf",
                    input);

        } catch (Exception e) {
            throw new RuntimeException("File conversion failed");
        }
    }
}