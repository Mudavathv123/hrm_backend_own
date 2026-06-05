package com.hrms.hrm.payroll.model;

import java.time.LocalDateTime;
import java.util.UUID;

<<<<<<< HEAD
import jakarta.persistence.*;
=======
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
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

<<<<<<< HEAD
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

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
