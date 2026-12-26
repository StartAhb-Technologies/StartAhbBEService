package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.*;
import com.example.Start_up_crm_client_service.entity.WorkExperience;

import java.util.List;

public interface ProfessionalInformationService {

    WorkExperienceResponse createWorkExperience(WorkExperienceRequest workExperienceRequest);

    WorkExperienceResponse updateWorkExperience(Long id, WorkExperienceRequest request);

    List<WorkExperienceResponse> getAllWorkExperiences(Long employeeId);

    WorkExperienceResponse getWorkExperienceById(Long id);

    TotalExperienceResponse getTotalExperience();

    void recalculateAndUpdateAllExperiences(Long employeeId);

    void deleteWorkExperience(Long id);

    EmployeeCardResponse addEmployeeCard(EmployeeCardRequest employeeCardRequest);

    EmployeeCardResponse getEmployeeCard(Long employeeId);

    void deleteEmployeeCardPhoto(Long employeeId);

    void deleteEmployeeCardSignature(Long employeeId);

    byte[] getPhoto(Long employeeId);

    byte[] getSignature(Long employeeId);

    boolean hasPhoto(Long employeeId);

    boolean hasSignature(Long employeeId);

    EmployeeEducationResponse createEmployeeEducation(EmployeeEducationRequest employeeEducationRequest);

    EmployeeEducationResponse getEmployeeEducation(Long employeeId);

    EmployeeEducationResponse updateEmployeeEducation(Long id, EmployeeEducationRequest employeeEducationRequest);
}
