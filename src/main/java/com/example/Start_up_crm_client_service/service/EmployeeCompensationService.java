package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.EmployeeCompensationRequest;
import com.example.Start_up_crm_client_service.dto.EmployeeCompensationResponse;
import com.example.Start_up_crm_client_service.entity.EmployeeCompensation;

public interface EmployeeCompensationService
{

    EmployeeCompensationResponse getCurrentEmployeeCompensation();

}
