package com.example.Start_up_crm_client_service.service;

public interface OtpService {

    String generateOtp(String email);

    boolean verifyOtp(String email, String otp);

}