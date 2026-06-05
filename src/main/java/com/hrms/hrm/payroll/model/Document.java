package com.hrms.hrm.payroll.model;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID employeeId;

    private String documnetType;

    private String contentType;

    private String fileName;

    private Long fileSize;

    private String localPath;

    private String s3Url;

    private UUID uploadedBy;

    private LocalDateTime uploadedAt;

    @Column(name = "document_type")
    private String documentType;

    @Builder.Default
    @Column(name = "download_count", nullable = false)
    private Integer downloadCount = 0;

    @PostLoad
    @PrePersist
    @PreUpdate
    private void normalizeDefaults() {
        if (downloadCount == null) {
            downloadCount = 0;
        }
    }

}
