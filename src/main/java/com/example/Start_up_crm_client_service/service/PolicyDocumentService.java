package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PolicyDocumentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PolicyDocumentService {

    // Scenario 1 — only PUBLISHED documents, with metadata, sorted by category.
    List<PolicyDocumentResponse> getPublishedPolicies();

    // HR/Admin management listing — all statuses.
    List<PolicyDocumentResponse> getAllPoliciesForAdmin();

    // Scenario 2 — view (inline, streamed).
    PolicyFilePayload getPolicyForView(Long id, boolean isPrivileged);

    // Scenario 3 — download (attachment, streamed).
    PolicyFilePayload getPolicyForDownload(Long id, boolean isPrivileged);

    // HR upload — manual file storage + metadata persistence.
    PolicyDocumentResponse uploadPolicy(String title, String description, String category,
                                         String status, MultipartFile file, String uploadedBy);

    PolicyDocumentResponse updateStatus(Long id, String status);

    void deletePolicy(Long id);
}
