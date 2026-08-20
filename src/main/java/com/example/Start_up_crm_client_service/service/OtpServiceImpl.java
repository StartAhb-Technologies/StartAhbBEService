package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.model.OtpDetails;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpServiceImpl implements OtpService {

    private static final int OTP_EXPIRY_MINUTES = 5;

    private final ConcurrentHashMap<String, OtpDetails> otpStore = new ConcurrentHashMap<>();

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateOtp(String email) {

        String otp = String.valueOf(100000 + secureRandom.nextInt(900000));

        OtpDetails otpDetails = new OtpDetails(
                otp,
                LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)
        );

        otpStore.put(email, otpDetails);

        return otp;
    }

    @Override
    public boolean verifyOtp(String email, String otp) {

        OtpDetails otpDetails = otpStore.get(email);

        if (otpDetails == null) {
            return false;
        }

        if (LocalDateTime.now().isAfter(otpDetails.getExpiryTime())) {
            otpStore.remove(email);
            return false;
        }

        if (!otpDetails.getOtp().equals(otp)) {
            return false;
        }

        otpStore.remove(email);

        return true;
    }
}