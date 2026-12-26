package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.DependentDto;
import com.example.Start_up_crm_client_service.dto.FamilyInfoDto;
import com.example.Start_up_crm_client_service.entity.Dependent;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;
import com.example.Start_up_crm_client_service.enums.MaritalType;
import com.example.Start_up_crm_client_service.repository.DependentRepository;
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

    private final DependentRepository repo;

    private Long getCurrentUserId(){
        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        return principal.getId();
    }
    @Transactional(readOnly = true)

    public Optional<FamilyInfo> getFamilyInfoByUserId(Long userId) {

        return repository.findByUserId(userId);
    }


    public Optional<List<Dependent>> getDependents(Long userId) {
        return repo.findByUserId(userId);  // Ownership validated
    }
    @Transactional
    public void saveFamilyInformation(FamilyInfoDto dto) {
        Long userId = getCurrentUserId();

        // Upsert: look up existing row by userId, update it; else create new
        FamilyInfo entity = repository.findByUserId(userId)
                .orElseGet(() -> {
                    FamilyInfo newEntity = new FamilyInfo();
                    newEntity.setUserId(userId);
                    return newEntity;
                });

        entity.setFatherName(dto.getFatherName());
        entity.setFatherDob(dto.getFatherDob());
        entity.setMotherName(dto.getMotherName());
        entity.setMotherDob(dto.getMotherDob());
        entity.setMaritalStatus(dto.getMaritalStatus());

        repository.save(entity);   // Hibernate now knows the id → UPDATE

        if (dto.getMaritalStatus() == MaritalType.Single) {
            repo.deleteByUserId(userId);
        }
    }

    @Transactional
    public void saveDependent (DependentDto dto){
        Long userId = getCurrentUserId();
        Dependent entity = new Dependent();
        entity.setUserId(userId);
        entity.setDependentName(dto.getDependentName());
        entity.setDependentDob(dto.getDependentDob());
        entity.setDependentGender(dto.getDependentGender());
        entity.setDependentRelation(dto.getDependentRelation());
        entity.setDependentRemarks(dto.getDependentRemarks());
        repo.save(entity);
    }

    @Transactional
    public void updateFamilyInformation(Long id, FamilyInfoDto dto){
        FamilyInfo familyInfo = repository.findById(id).orElseThrow(()-> new RuntimeException("FamilyInfo not found"));
        if (familyInfo.getFatherName()!=null){
            familyInfo.setFatherName(dto.getFatherName());
        }
        if (familyInfo.getFatherDob()!=null){
            familyInfo.setFatherDob(dto.getFatherDob());
        }
        if (familyInfo.getMotherName()!=null){
            familyInfo.setMotherName(dto.getMotherName());
        }
        if (familyInfo.getMotherDob()!=null){
            familyInfo.setMotherDob(dto.getMotherDob());
        }
        if (familyInfo.getMaritalStatus()!=null){
            familyInfo.setMaritalStatus(dto.getMaritalStatus());
        }
        repository.save(familyInfo);
    }
    @Transactional
    public void updateDependents(Long id , DependentDto dto){
        Dependent entity = repo.findById(id).orElseThrow(()-> new RuntimeException("Dependent not found"));
        if (entity.getDependentName()!=null){
            entity.setDependentName(dto.getDependentName());
        }
        if (entity.getDependentRelation()!=null){
            entity.setDependentRelation(dto.getDependentRelation());
        }
        if (entity.getDependentDob()!=null){
            entity.setDependentDob(dto.getDependentDob());
        }

        if (entity.getDependentGender()!=null){
            entity.setDependentGender(dto.getDependentGender());
        }
        if (entity.getDependentRemarks()!=null){
            entity.setDependentRemarks(dto.getDependentRemarks());
        }
        repo.save(entity);
    }
    @Transactional
    public void deleteDependent(Long id){
        repo.deleteById(id);
    }
    @Transactional
    public void deleteAllDependents(Long userId){
        repo.deleteAllByUserId(userId);
    }
}
