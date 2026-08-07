package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.SocialProfileRequest;
import com.example.Start_up_crm_client_service.dto.SocialProfileResponse;

public interface SocialProfileService {

    SocialProfileResponse saveProfile(SocialProfileRequest request);

    SocialProfileResponse getProfile(Long employeeId);

    SocialProfileResponse getMyProfile(Long userId);

    SocialProfileResponse updateProfile(Long employeeId,
                                        SocialProfileRequest request);
}