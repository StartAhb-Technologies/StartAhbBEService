package com.example.Start_up_crm_client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response shape kept 100% compatible with the existing Angular
 * PolicyDocument model (id, title, description, category, lastUpdated,
 * downloadUrl, size) used in employee-hr-policies.component.ts.
 *
 * "status" is an additional, optional field only populated for the
 * HR/Admin management endpoints — the Angular model simply ignores it,
 * so nothing on the existing UI (filter, grouping, etc.) is disturbed.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolicyDocumentResponse {
    private String id;
    private String title;
    private String description;
    private String category;
    private String lastUpdated;   // ISO date, e.g. 2026-02-12
    private String downloadUrl;   // points to the /{id}/download endpoint
    private String viewUrl;       // points to the /{id}/view endpoint
    private String size;          // human readable, e.g. "1.2 MB"
    private String fileType;      // e.g. application/pdf
    private String status;        // DRAFT / PUBLISHED / ARCHIVED (admin views only)
}
