package com.example.Start_up_crm_client_service.entity;

import com.example.Start_up_crm_client_service.enums.PolicyStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Represents a company policy document available in the HR Policies Repository.
 *
 * IMPORTANT: This is a brand-new, standalone table ("policy_documents") that has
 * NO foreign key relationship to Employee / ClientHr / any existing HR tables.
 * It does not modify or depend on the existing HR module schema in any way.
 *
 * The actual file bytes are NOT stored in the database. Files are stored manually
 * on disk (configured storage folder) and this table only stores the metadata +
 * the path/reference required to locate the file on disk.
 */
@Entity
@Table(name = "policy_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 150)
    private String category;

    /**
     * Original file name as uploaded by HR (e.g. "Leave-Policy-2026.pdf").
     * Preserved so that downloads keep the correct, human-readable file name.
     */
    @Column(nullable = false, length = 255)
    private String originalFileName;

    /**
     * The unique, sanitized file name actually used on disk to avoid collisions
     * and path traversal issues. This is never exposed to the client.
     */
    @Column(nullable = false, length = 255)
    private String storedFileName;

    /**
     * Absolute/relative path (folder) on disk where the file physically lives.
     * Manual storage location — configured via policy.storage.location.
     */
    @Column(nullable = false, length = 500)
    private String storagePath;

    @Column(nullable = false, length = 150)
    private String contentType;

    @Column(nullable = false)
    private Long fileSizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PolicyStatus status;

    @Column(length = 150)
    private String uploadedBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) {
            this.status = PolicyStatus.PUBLISHED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
