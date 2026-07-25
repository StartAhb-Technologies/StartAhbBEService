package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsRequest;
import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsResponse;
import com.example.Start_up_crm_client_service.dto.EmployeeResponse;
import com.example.Start_up_crm_client_service.dto.UserDto;

import com.example.Start_up_crm_client_service.entity.EmployeeOtherDetails;
import com.example.Start_up_crm_client_service.feign.AuthServiceClient;
import com.example.Start_up_crm_client_service.repository.EmployeeOtherDetailsRepository;

import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.RequiredArgsConstructor;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeOtherDetailServiceImpl implements EmployeeOtherDetailService {

    private final EmployeeOtherDetailsRepository employeeOtherDetailsRepository;
    private final AuthServiceClient authServiceClient;


    private JwtPrincipal getPrincipal() {
        return (JwtPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private Long getCurrentUserId() {
        JwtPrincipal principal = getPrincipal();

        System.out.println("🔥 JWT PRINCIPAL: " + principal);
        System.out.println("🔥 USER ID FROM TOKEN: " + principal.getId());

        return principal.getId();
    }
    private String getCurrentUsername() {
        return getPrincipal().getUsername();
    }



    private EmployeeOtherDetailsResponse mapToResponse(@NonNull EmployeeOtherDetails details) {
        return EmployeeOtherDetailsResponse.builder()
                .id(details.getId())
                .employeeId(details.getEmployeeId())
                .customerId(details.getCustomerId())
                .assetId(details.getAssetId())
                .clientCode(details.getClientCode())
                .build();
    }

    @Override
    public EmployeeOtherDetailsResponse save(@NonNull EmployeeOtherDetailsRequest request) {

        EmployeeOtherDetails details = EmployeeOtherDetails.builder()
                .employeeId(request.getEmployeeId())
                .customerId(request.getCustomerId())
                .assetId(request.getAssetId())
                .clientCode(request.getClientCode())
                .build();

        EmployeeOtherDetails savedDetails = employeeOtherDetailsRepository.save(details);

        return mapToResponse(savedDetails);
    }

    @Override
    public EmployeeOtherDetailsResponse getByEmployeeId(Long employeeId) {

        String email = getCurrentUsername();

        UserDto employee = authServiceClient.getUserByEmail(email);

        String clientCode = employee.getClientCode();

        EmployeeOtherDetails details = employeeOtherDetailsRepository
                .findByClientCode(clientCode)
                .orElseThrow(() ->
                        new RuntimeException("Employee Other Details not found"));

        return mapToResponse(details);
    }

    @Override
    public EmployeeOtherDetailsResponse update(@NonNull EmployeeOtherDetailsRequest request) {

        String email = getCurrentUsername();

        UserDto employee = authServiceClient.getUserByEmail(email);

        String clientCode = employee.getClientCode();

        EmployeeOtherDetails details = employeeOtherDetailsRepository
                .findByClientCode(clientCode)
                .orElseThrow(() ->
                        new RuntimeException("Employee Other Details not found"));

        details.setCustomerId(request.getCustomerId());
        details.setAssetId(request.getAssetId());
        details.setClientCode(clientCode);

        EmployeeOtherDetails updatedDetails = employeeOtherDetailsRepository.save(details);

        return mapToResponse(updatedDetails);
    }

    @Override
    public EmployeeOtherDetailsResponse getMyDetails() {

        // Get logged-in user's email from JWT
        String email = getCurrentUsername();

        // Get user details from Authentication Service
        UserDto user = authServiceClient.getUserByEmail(email);

        String clientCode = user.getClientCode();

        // Find Employee Other Details using clientCode
        EmployeeOtherDetails details = employeeOtherDetailsRepository
                .findByClientCode(clientCode)
                .orElseThrow(() ->
                        new RuntimeException("Employee Other Details not found"));

        return mapToResponse(details);
    }
}