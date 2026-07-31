package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.EmployeeAssetsResponse;
import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsRequest;
import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsResponse;
import com.example.Start_up_crm_client_service.entity.EmployeeOtherDetails;

import java.util.List;

public interface EmployeeOtherDetailService
{
    EmployeeOtherDetailsResponse save(EmployeeOtherDetailsRequest details);
   List<EmployeeOtherDetailsResponse> getByEmployeeId(Long employeeId);
    EmployeeOtherDetailsResponse update(EmployeeOtherDetailsRequest details);
    EmployeeAssetsResponse getMyDetails();
}
