package com.example.Start_up_crm_client_service.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ProfileResponse {
    private Long userId;
    private String photo;
    private String signature;
    private String success;
}