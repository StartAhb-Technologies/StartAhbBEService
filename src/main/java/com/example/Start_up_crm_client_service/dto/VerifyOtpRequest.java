package com.example.Start_up_crm_client_service.dto;

import lombok.Data;

@Data
public class VerifyOtpRequest {

    private String email;
    private String otp;
}