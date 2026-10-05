package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.BasicInformationRequest;
import com.example.Start_up_crm_client_service.dto.BasicInformationResponse;

import java.util.List;

public interface BasicInformationService {

    BasicInformationResponse saveBasicInformation(
            BasicInformationRequest request,
            String clientCode,
            String companyName
    );

    List<BasicInformationResponse> getAllBasicInformation(
            String clientCode,
            String companyName
    );

    BasicInformationResponse getBasicInformation(
            String employeeCode
    );

    BasicInformationResponse getMyBasicInformation(Long userId);

    BasicInformationResponse updateBasicInformation(
            String employeeCode,
            BasicInformationRequest request
    );

    void deleteBasicInformation(
            String employeeCode
    );

}