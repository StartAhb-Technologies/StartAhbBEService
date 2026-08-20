package com.example.Start_up_crm_client_service.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollDocumentResponse {

    private Long id;

    private LocalDateTime updatedAt;

    private String downloadUrl;

    private String size;

    private String fileType;
}