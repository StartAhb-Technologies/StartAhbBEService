package com.example.Start_up_crm_client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialProfileResponse {

    private Long id;
    private Long userId;
    private String about;
}