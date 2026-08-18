package com.example.Start_up_crm_client_service.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserDocumentUpdateRequest
{
    private Long id;
    private String comments;
    private LocalDate expiryDate;

}
