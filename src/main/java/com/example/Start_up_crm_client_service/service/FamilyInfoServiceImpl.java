package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.DependentDto;
import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.Dependent;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;
import com.example.Start_up_crm_client_service.repository.FamilyInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FamilyInfoServiceImpl implements FamilyInfoService{

    private final FamilyInfoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public Optional<FamilyInfo> getFamilyInfoByUserId(Long userId) {
        return repository.findByUserId(userId);
    }

    @Override
    @Transactional
    public void saveFamilyInformation(FamilyInfoDto dto) {
        FamilyInfo entity = new FamilyInfo();

        entity.setUserId(dto.getUserId());
        entity.setFatherName(dto.getFatherName());
        entity.setFatherDob(dto.getFatherDob());
        entity.setMotherName(dto.getMotherName());
        entity.setMotherDob(dto.getMotherDob());
        entity.setMaritalStatus(dto.getMaritalStatus());

        if (dto.getDependents() != null && !dto.getDependents().isEmpty()) {
            for (DependentDto depDto : dto.getDependents()) {
                Dependent dependent = new Dependent();
                dependent.setDependentName(depDto.getDependentName());
                dependent.setDependentRelation(depDto.getDependentRelation());
                dependent.setDependentDob(depDto.getDependentDob());
                dependent.setDependentGender(depDto.getDependentGender());
                dependent.setDependentRemarks(depDto.getDependentRemarks());

                entity.addDependent(dependent);
            }
        }
        repository.save(entity);
    }

}
