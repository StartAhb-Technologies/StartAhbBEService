package com.example.Start_up_crm_client_service.service;


import com.example.Start_up_crm_client_service.dto.DependentDto;
import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;

import java.util.List;
import java.util.Optional;

public interface FamilyInfoService {

    Optional<FamilyInfo> getFamilyInfoByUserId(Long userId);
    Optional<DependentDto> getDependentsById(Long familyId);
    void saveFamilyInformation(FamilyInfoDto dto);

}
