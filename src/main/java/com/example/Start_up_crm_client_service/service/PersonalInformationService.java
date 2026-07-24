package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PersonalInformationRequest;
import com.example.Start_up_crm_client_service.dto.PersonalInformationResponse;
import com.example.Start_up_crm_client_service.entity.UserDocuments;
import org.springframework.web.multipart.MultipartFile;

public interface PersonalInformationService {

    PersonalInformationResponse getPersonalInformation(Long userId);

    PersonalInformationResponse updatePersonalInformation(
            Long userId,
            PersonalInformationRequest request
    );

    // ================= Documents =================

    UserDocuments uploadProfilePhoto(Long userId, MultipartFile file);

    UserDocuments uploadSignature(Long userId, MultipartFile file);

    UserDocuments getDocuments(Long userId);

    void deleteProfilePhoto(Long userId);

    void deleteSignature(Long userId);
}