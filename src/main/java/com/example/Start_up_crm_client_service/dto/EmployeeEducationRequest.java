package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.entity.StatusEducation;
import lombok.Data;

@Data
public class EmployeeEducationRequest {
    private long employeeId;
    private String degree;
    private String fieldOfStudy;
    private long year;
    private StatusEducation status;
}
