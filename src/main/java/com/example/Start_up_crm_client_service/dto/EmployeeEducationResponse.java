package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.entity.StatusEducation;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
public class EmployeeEducationResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private long employeeId;
    private String degree;
    private String fieldOfStudy;
    private long year;
    private StatusEducation status;
}
