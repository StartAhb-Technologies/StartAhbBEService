package com.example.Start_up_crm_client_service.dto;

import lombok.Data;

import java.time.LocalDate;
@Data
public class WorkExperienceResponse {
    private long id;
    private long employeeId;
    private boolean isFresher;
    private String previousCompany;
    private String previousDesignation;
    private LocalDate fromDate;
    private LocalDate toDate;
    private long noOfMonths;
    private String jobDescription;
}
