package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.ProfileRequest;
import com.example.Start_up_crm_client_service.dto.ProfileResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {

    ProfileResponse createProfile(ProfileRequest request);

    ProfileResponse getProfile();

    ProfileResponse uploadProfilePhoto(MultipartFile photo);

    void deleteProfilePhoto();

    ProfileResponse uploadProfileSignature(MultipartFile signature);

    void deleteProfileSignature();
}