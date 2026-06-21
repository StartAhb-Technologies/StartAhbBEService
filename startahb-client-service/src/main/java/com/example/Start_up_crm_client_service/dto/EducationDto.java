package com.example.Start_up_crm_client_service.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EducationDto {
    private String highestQualification;
    private String specialization;
    private String university;
    private Integer passedOutYear;
}