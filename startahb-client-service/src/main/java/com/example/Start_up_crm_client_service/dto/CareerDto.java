package com.example.Start_up_crm_client_service.dto;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CareerDto {
    private List<String> skills;
    private String certifications;
    private String linkedInUrl;
    private String resumeUrl;
}