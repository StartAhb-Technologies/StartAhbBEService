package com.example.Start_up_crm_client_service.service;


import com.example.Start_up_crm_client_service.dto.DependentDto;
import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.Dependent;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;

import java.util.List;
import java.util.Optional;

public interface FamilyInfoService {

    Optional<FamilyInfo> getFamilyInfoByUserId(Long userId);
    Optional<List<Dependent>> getDependents(Long userId);
    void saveFamilyInformation(FamilyInfoDto dto);
    void saveDependent(DependentDto dto);
    void updateFamilyInformation(Long id , FamilyInfoDto familyInfo);
    void updateDependents(Long id , DependentDto dependentDto);
    void deleteDependent(Long id);
    void deleteAllDependents(Long userId);
}
