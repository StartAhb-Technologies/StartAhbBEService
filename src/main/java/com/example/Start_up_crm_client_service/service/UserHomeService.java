package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.UserHomeRequest;
import com.example.Start_up_crm_client_service.dto.UserHomeResponse;

public interface UserHomeService {

    UserHomeResponse getEmployeeHome();
    UserHomeResponse createEmployeeHome(UserHomeRequest userHomeRequest);
    UserHomeResponse updateEmployeeHome(UserHomeRequest userHomeRequest);
    void deleteUserByEmployeeId();

}
