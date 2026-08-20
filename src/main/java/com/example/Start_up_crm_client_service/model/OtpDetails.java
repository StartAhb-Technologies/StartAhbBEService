package com.example.Start_up_crm_client_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class OtpDetails {

    private String otp;
    private LocalDateTime expiryTime;
}