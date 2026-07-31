package com.example.Start_up_crm_client_service.service;


import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;

import java.util.Optional;

public interface FamilyInfoService {

    Optional<FamilyInfo> getFamilyInfoByUserId(Long userId);

    void saveFamilyInformation(FamilyInfoDto dto);
}
