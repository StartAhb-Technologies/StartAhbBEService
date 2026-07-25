package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.SocialProfileRequest;
import com.example.Start_up_crm_client_service.dto.SocialProfileResponse;
import com.example.Start_up_crm_client_service.entity.SocialProfile;
import com.example.Start_up_crm_client_service.repository.SocialProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SocialProfileServiceImpl implements SocialProfileService {

    private final SocialProfileRepository repository;

    @Override
    public SocialProfileResponse saveProfile(SocialProfileRequest request) {

        if (repository.existsByEmployeeId(request.getEmployeeId())) {
            throw new RuntimeException("Social Profile already exists for Employee ID : " + request.getEmployeeId());
        }

        SocialProfile profile = mapToEntity(request);

        SocialProfile saved = repository.save(profile);

        return mapToResponse(saved);
    }

    @Override
    public SocialProfileResponse getProfile(Long employeeId) {

        SocialProfile profile = repository.findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new RuntimeException("Social Profile not found"));

        return mapToResponse(profile);
    }

    @Override
    public SocialProfileResponse getMyProfile(Long userId) {

        SocialProfile profile = repository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Your social profile data is not available."));

        return mapToResponse(profile);
    }

    

    @Override
    public SocialProfileResponse updateProfile(Long employeeId,
                                               SocialProfileRequest request) {

        SocialProfile profile = repository.findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new RuntimeException("Social Profile not found"));

        profile.setEmployeeCode(request.getEmployeeCode());
        profile.setEmployeeName(request.getEmployeeName());
        profile.setCompany(request.getCompany());
        profile.setDepartment(request.getDepartment());
        profile.setAbout(request.getAbout());
        profile.setPrefix(request.getPrefix());
        profile.setFirstName(request.getFirstName());
        profile.setMiddleName(request.getMiddleName());
        profile.setLastName(request.getLastName());
        profile.setSignature(request.getSignature());
        profile.setWorkCompany(request.getWorkCompany());
        profile.setDesignation(request.getDesignation());
        profile.setExperience(request.getExperience());
        profile.setEducation(request.getEducation());
        profile.setQualification(request.getQualification());
        profile.setPassingYear(request.getPassingYear());
        profile.setHobbies(request.getHobbies());

        SocialProfile updated = repository.save(profile);

        return mapToResponse(updated);
    }

    // ---------------- Helper Methods ----------------

    private SocialProfile mapToEntity(SocialProfileRequest request) {

        return SocialProfile.builder()
                .employeeId(request.getEmployeeId())
                .employeeCode(request.getEmployeeCode())
                .employeeName(request.getEmployeeName())
                .company(request.getCompany())
                .department(request.getDepartment())
                .about(request.getAbout())
                .prefix(request.getPrefix())
                .firstName(request.getFirstName())
                .middleName(request.getMiddleName())
                .lastName(request.getLastName())
                .signature(request.getSignature())
                .workCompany(request.getWorkCompany())
                .designation(request.getDesignation())
                .experience(request.getExperience())
                .education(request.getEducation())
                .qualification(request.getQualification())
                .passingYear(request.getPassingYear())
                .hobbies(request.getHobbies())
                .build();
    }

    private SocialProfileResponse mapToResponse(SocialProfile profile) {

        return SocialProfileResponse.builder()
                .id(profile.getId())
                .employeeId(profile.getEmployeeId())
                .employeeCode(profile.getEmployeeCode())
                .employeeName(profile.getEmployeeName())
                .company(profile.getCompany())
                .department(profile.getDepartment())
                .about(profile.getAbout())
                .prefix(profile.getPrefix())
                .firstName(profile.getFirstName())
                .middleName(profile.getMiddleName())
                .lastName(profile.getLastName())
                .signature(profile.getSignature())
                .workCompany(profile.getWorkCompany())
                .designation(profile.getDesignation())
                .experience(profile.getExperience())
                .education(profile.getEducation())
                .qualification(profile.getQualification())
                .passingYear(profile.getPassingYear())
                .hobbies(profile.getHobbies())
                .build();
    }
}