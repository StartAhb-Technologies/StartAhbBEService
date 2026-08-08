package com.example.Start_up_crm_client_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PolicyStatusUpdateRequest {

    @NotBlank(message = "status is required")
    private String status; // DRAFT | PUBLISHED | ARCHIVED
}
