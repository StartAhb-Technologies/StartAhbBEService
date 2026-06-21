package com.example.Start_up_crm_client_service.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmergencyContactDto {
    private String name;
    private String relation;
    private String phone;
    private String alternatePhone;
}