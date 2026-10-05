package com.example.Start_up_crm_client_service.dto;

import lombok.Data;

@Data
public class EmployeeCardResponse {
    private boolean photo;
    private boolean signature;
    private long employeeId;
    private String success;
}
