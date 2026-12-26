package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.HobbiesRequest;
import com.example.Start_up_crm_client_service.dto.HobbiesResponse;
import com.example.Start_up_crm_client_service.dto.SocialProfileRequest;
import com.example.Start_up_crm_client_service.dto.SocialProfileResponse;

import java.util.List;

public interface SocialProfileService {

    SocialProfileResponse addAbout(SocialProfileRequest request);

    SocialProfileResponse getAbout(Long userId);

    SocialProfileResponse updateAbout(Long id,SocialProfileRequest request);

    HobbiesResponse addHobby(HobbiesRequest request);

    List<HobbiesResponse> getHobby(Long userId);

    HobbiesResponse updateHobby(Long id, HobbiesRequest request);

    void deleteHobby(Long id);
}