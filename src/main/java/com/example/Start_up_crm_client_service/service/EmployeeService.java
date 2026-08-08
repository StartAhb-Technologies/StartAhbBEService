package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.*;


import java.util.List;

public interface EmployeeService {

    EmployeeResponse addEmployee(AddEmployeeRequest request, String clientCode, String companyName);

    List<EmployeeResponse> getByClientCodeAndCompany(String clientCode, String companyName);

    EmployeeResponse getByIdAndClientCode(Long id, String clientCode);

    EmployeeResponse updateEmployee(Long id, AddEmployeeRequest request, String clientCode);

    WorkExperienceResponse createWorkExperience(WorkExperienceRequest workExperienceRequest);

    WorkExperienceResponse updateWorkExperience(Long id, WorkExperienceRequest request);

    List<WorkExperienceResponse> getAllWorkExperiences(Long employeeId);

    WorkExperienceResponse getWorkExperienceById(Long id);

    void deleteWorkExperience(Long id);

    void deleteEmployee(Long id, String clientCode, String companyName);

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