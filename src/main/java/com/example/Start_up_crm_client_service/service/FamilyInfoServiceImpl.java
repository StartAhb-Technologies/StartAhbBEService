package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.DependentDto;
import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.Dependent;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;
import com.example.Start_up_crm_client_service.repository.FamilyInfoRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FamilyInfoServiceImpl implements FamilyInfoService{

    private final FamilyInfoRepository repository;

    private Long getCurrentUserId(){
        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
                return principal.getId();
    }

    @Override
    @Transactional(readOnly = true)

    public Optional<FamilyInfo> getFamilyInfoByUserId(Long userId) {

        return repository.findByUserId(userId);
    }

    @Override
    public Optional<DependentDto> getDependentsById(Long familyId) {

        return Optional.empty();

    }

    @Override
    @Transactional
    public void saveFamilyInformation(FamilyInfoDto dto) {

        Long currentUserId = getCurrentUserId();
        FamilyInfo entity = new FamilyInfo();
        entity.setUserId(currentUserId);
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
