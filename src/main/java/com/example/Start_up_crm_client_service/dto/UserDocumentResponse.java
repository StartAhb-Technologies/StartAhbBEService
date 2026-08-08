package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.entity.DocumentCategory;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class UserDocumentResponse
{
    private Long id;
    private Long userId;
    private String documentName;
    private String fileName;
    private DocumentCategory category;
    private String comments;
    private LocalDate expiryDate;
    private String lastUpdated;
}
