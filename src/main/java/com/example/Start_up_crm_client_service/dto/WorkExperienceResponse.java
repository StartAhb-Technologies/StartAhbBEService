package com.example.Start_up_crm_client_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
@Data
public class WorkExperienceResponse {
    private long id;
    private long employeeId;
    @JsonProperty("isFresher")
    private boolean isFresher;
    private String previousCompany;
    private String previousDesignation;
    private LocalDate fromDate;
    private LocalDate toDate;
    private long noOfMonths;
    private String jobDescription;
    private long totalMonths;
    private long totalYears;
}
