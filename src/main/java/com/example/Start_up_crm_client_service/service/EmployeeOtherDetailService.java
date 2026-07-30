package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsRequest;
import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsResponse;
import com.example.Start_up_crm_client_service.entity.EmployeeOtherDetails;

public interface EmployeeOtherDetailService
{
    EmployeeOtherDetailsResponse save(EmployeeOtherDetailsRequest details);
    EmployeeOtherDetailsResponse getByEmployeeId(Long employeeId);
    EmployeeOtherDetailsResponse update(EmployeeOtherDetailsRequest details);
    EmployeeOtherDetailsResponse getMyDetails();
}
