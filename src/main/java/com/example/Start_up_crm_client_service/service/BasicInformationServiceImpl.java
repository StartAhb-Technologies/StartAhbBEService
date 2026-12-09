package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.BasicInformationRequest;
import com.example.Start_up_crm_client_service.dto.BasicInformationResponse;
import com.example.Start_up_crm_client_service.entity.BasicInformation;
import com.example.Start_up_crm_client_service.repository.BasicInformationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BasicInformationServiceImpl
        implements BasicInformationService {

    private final BasicInformationRepository repository;

    // =====================================================
    // SAVE
    // =====================================================

    @Override
    public BasicInformationResponse saveBasicInformation(
            BasicInformationRequest request,
            String clientCode,
            String companyName) {

        if (repository.existsByEmployeeCode(request.getEmployeeCode())) {
            throw new RuntimeException("Employee Code already exists");
        }

        if (repository.existsByWorkEmail(request.getWorkEmail())) {
            throw new RuntimeException("Work Email already exists");
        }

        BasicInformation employee = mapToEntity(request);

        employee.setClientCode(clientCode);
        employee.setCompanyName(companyName);

        employee = repository.save(employee);

        return mapToResponse(employee);
    }

    // =====================================================
    // GET ALL
    // =====================================================

    @Override
    public List<BasicInformationResponse> getAllBasicInformation(
            String clientCode,
            String companyName) {

        return repository
                .findByClientCodeAndCompanyName(
                        clientCode,
                        companyName
                )
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

    }

    // =====================================================
    // GET ONE
    // =====================================================

    @Override
    public BasicInformationResponse getBasicInformation(
            String employeeCode) {

        BasicInformation employee =
                repository
                        .findByEmployeeCode(employeeCode)
                        .orElseThrow(() ->
                                new RuntimeException("Employee not found"));

        return mapToResponse(employee);

    }

    @Override
    public BasicInformationResponse getMyBasicInformation(Long userId) {

        BasicInformation employee =
                repository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));

        return mapToResponse(employee);

    }

    // =====================================================
    // UPDATE
    // =====================================================

    @Override
    public BasicInformationResponse updateBasicInformation(
            String employeeCode,
            BasicInformationRequest request) {

        BasicInformation employee =
                repository
                        .findByEmployeeCode(employeeCode)
                        .orElseThrow(() ->
                                new RuntimeException("Employee not found"));

        employee.setProfileImage(request.getProfileImage());
        employee.setSignature(request.getSignature());

        employee.setPrefix(request.getPrefix());
        employee.setFirstName(request.getFirstName());
        employee.setMiddleName(request.getMiddleName());
        employee.setLastName(request.getLastName());

        employee.setDateOfBirth(request.getDateOfBirth());

        employee.setGender(request.getGender());

        employee.setBloodGroup(request.getBloodGroup());

        employee.setNationality(request.getNationality());

        employee.setWorkEmail(request.getWorkEmail());

        employee.setMobileNumber(request.getMobileNumber());

        employee.setSkillType(request.getSkillType());

        employee.setBiometricId(request.getBiometricId());

        employee = repository.save(employee);

        return mapToResponse(employee);

    }

    // =====================================================
    // DELETE
    // =====================================================

    @Override
    public void deleteBasicInformation(
            String employeeCode) {

        BasicInformation employee =
                repository
                        .findByEmployeeCode(employeeCode)
                        .orElseThrow(() ->
                                new RuntimeException("Employee not found"));

        repository.delete(employee);

    }

    // =====================================================
    // ENTITY
    // =====================================================

    private BasicInformation mapToEntity(
            BasicInformationRequest request) {

        return BasicInformation.builder()

                .profileImage(request.getProfileImage())

                .signature(request.getSignature())

                .prefix(request.getPrefix())

                .firstName(request.getFirstName())

                .middleName(request.getMiddleName())

                .lastName(request.getLastName())

                .employeeCode(request.getEmployeeCode())

                .dateOfBirth(request.getDateOfBirth())

                .gender(request.getGender())

                .bloodGroup(request.getBloodGroup())

                .nationality(request.getNationality())

                .workEmail(request.getWorkEmail())

                .mobileNumber(request.getMobileNumber())

                .skillType(request.getSkillType())

                .biometricId(request.getBiometricId())

                .build();

    }

    // =====================================================
    // RESPONSE
    // =====================================================

    private BasicInformationResponse mapToResponse(
            BasicInformation employee) {

        return BasicInformationResponse.builder()

                .id(employee.getId())

                .profileImage(employee.getProfileImage())

                .signature(employee.getSignature())

                .prefix(employee.getPrefix())

                .firstName(employee.getFirstName())

                .middleName(employee.getMiddleName())

                .lastName(employee.getLastName())

                .employeeCode(employee.getEmployeeCode())

                .dateOfBirth(employee.getDateOfBirth())

                .gender(employee.getGender())

                .bloodGroup(employee.getBloodGroup())

                .nationality(employee.getNationality())

                .workEmail(employee.getWorkEmail())

                .mobileNumber(employee.getMobileNumber())

                .skillType(employee.getSkillType())

                .biometricId(employee.getBiometricId())

                .clientCode(employee.getClientCode())

                .companyName(employee.getCompanyName())

                .build();

    }

}