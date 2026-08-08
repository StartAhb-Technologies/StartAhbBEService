package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PolicyDocumentResponse;
import com.example.Start_up_crm_client_service.entity.PolicyDocument;
import com.example.Start_up_crm_client_service.entity.PolicyStatus;
import com.example.Start_up_crm_client_service.exception.PolicyNotFoundException;
import com.example.Start_up_crm_client_service.exception.PolicyStorageException;
import com.example.Start_up_crm_client_service.repository.PolicyDocumentRepository;
import com.example.Start_up_crm_client_service.storage.PolicyFileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class PolicyDocumentServiceImpl implements PolicyDocumentService {

    private final PolicyDocumentRepository policyDocumentRepository;
    private final PolicyFileStorageService policyFileStorageService;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDocumentResponse> getPublishedPolicies() {
        List<PolicyDocumentResponse> policies = policyDocumentRepository
                .findByStatusOrderByCategoryAscTitleAsc(PolicyStatus.PUBLISHED)
                .stream()
                .map(this::toResponse)
                .toList();

        log.info("Retrieved {} published policy document(s)", policies.size());
        return policies;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDocumentResponse> getAllPoliciesForAdmin() {
        return policyDocumentRepository.findAllByOrderByCategoryAscTitleAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyFilePayload getPolicyForView(Long id, boolean isPrivileged) {
        PolicyDocument document = fetchAccessiblePolicy(id, isPrivileged);
        log.info("Streaming policy document id={} for VIEW", id);
        return buildPayload(document);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyFilePayload getPolicyForDownload(Long id, boolean isPrivileged) {
        PolicyDocument document = fetchAccessiblePolicy(id, isPrivileged);
        log.info("Streaming policy document id={} for DOWNLOAD", id);
        return buildPayload(document);
    }

    @Override
    @Transactional
    public PolicyDocumentResponse uploadPolicy(String title, String description, String category,
                                                String status, MultipartFile file, String uploadedBy) {
        if (title == null || title.isBlank()) {
            throw new PolicyStorageException("Policy title is required");
        }
        if (category == null || category.isBlank()) {
            throw new PolicyStorageException("Policy category is required");
        }

        PolicyStatus resolvedStatus = parseStatus(status, PolicyStatus.PUBLISHED);

        String originalFileName = file.getOriginalFilename();
        String storedFileName = policyFileStorageService.store(file); // manual disk storage

        PolicyDocument document = PolicyDocument.builder()
                .title(title.trim())
                .description(description == null ? "" : description.trim())
                .category(category.trim())
                .originalFileName(originalFileName)
                .storedFileName(storedFileName)
                .storagePath(storedFileName)
                .contentType(resolveContentType(file))
                .fileSizeBytes(file.getSize())
                .status(resolvedStatus)
                .uploadedBy(uploadedBy)
                .build();

        PolicyDocument saved = policyDocumentRepository.save(document);
        log.info("HR '{}' uploaded new policy document id={} title='{}'", uploadedBy, saved.getId(), saved.getTitle());

        return toResponse(saved);
    }

    @Override
    @Transactional
    public PolicyDocumentResponse updateStatus(Long id, String status) {
        PolicyDocument document = policyDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Attempted to update status of non-existent policy document id={}", id);
                    return new PolicyNotFoundException("Policy document not found");
                });

        document.setStatus(parseStatus(status, document.getStatus()));
        PolicyDocument saved = policyDocumentRepository.save(document);
        log.info("Policy document id={} status updated to {}", id, saved.getStatus());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deletePolicy(Long id) {
        PolicyDocument document = policyDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Attempted to delete non-existent policy document id={}", id);
                    return new PolicyNotFoundException("Policy document not found");
                });

        policyDocumentRepository.delete(document);
        policyFileStorageService.delete(document.getStoredFileName());
        log.info("Policy document id={} deleted", id);
    }

    // ── Helpers ─────────────────────────────────────────────

    private PolicyDocument fetchAccessiblePolicy(Long id, boolean isPrivileged) {
        PolicyDocument document = policyDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Policy document id={} not found", id);
                    return new PolicyNotFoundException("Requested policy document was not found");
                });

        // Non-privileged (employee) users may only access PUBLISHED documents.
        // Anything else behaves exactly like "not found" so we never confirm
        // the existence of restricted/unpublished documents to unauthorized callers.
        if (!isPrivileged && document.getStatus() != PolicyStatus.PUBLISHED) {
            log.warn("Blocked access to non-published policy document id={} for non-privileged caller", id);
            throw new PolicyNotFoundException("Requested policy document was not found");
        }

        return document;
    }

    private PolicyFilePayload buildPayload(PolicyDocument document) {
        try {
            var resource = policyFileStorageService.loadAsResource(document.getStoredFileName());
            return new PolicyFilePayload(
                    resource,
                    document.getContentType(),
                    document.getOriginalFileName(),
                    document.getFileSizeBytes()
            );
        } catch (PolicyStorageException e) {
            log.error("Failed to load file for policy document id={}", document.getId(), e);
            throw e;
        }
    }

    private PolicyStatus parseStatus(String status, PolicyStatus fallback) {
        if (status == null || status.isBlank()) {
            return fallback;
        }
        try {
            return PolicyStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new PolicyStorageException("Invalid status value: " + status);
        }
    }

    private String resolveContentType(MultipartFile file) {
        String contentType = file.getContentType();
        return (contentType == null || contentType.isBlank()) ? "application/octet-stream" : contentType;
    }

    private PolicyDocumentResponse toResponse(PolicyDocument document) {
        return PolicyDocumentResponse.builder()
                .id(String.valueOf(document.getId()))
                .title(document.getTitle())
                .description(document.getDescription())
                .category(document.getCategory())
                .lastUpdated(document.getUpdatedAt().format(DATE_FORMAT))
                .downloadUrl("/api/v1/permissions/policies/" + document.getId() + "/download")
                .viewUrl("/api/v1/permissions/policies/" + document.getId() + "/view")
                .size(formatFileSize(document.getFileSizeBytes()))
                .fileType(document.getContentType())
                .status(document.getStatus().name())
                .build();
    }

    private String formatFileSize(Long bytes) {
        if (bytes == null || bytes <= 0) {
            return "0 KB";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.ROOT, "%.0f KB", kb);
        }
        double mb = kb / 1024.0;
        return String.format(Locale.ROOT, "%.1f MB", mb);
    }
}
