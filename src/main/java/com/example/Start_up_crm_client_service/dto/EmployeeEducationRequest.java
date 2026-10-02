package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.enums.StatusEducation;
import lombok.Data;

@Data
public class EmployeeEducationRequest {
    private long employeeId;
    private String college;
    private String degree;
    private String field;
    private long year;
    private StatusEducation status;
}
