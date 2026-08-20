package com.example.Start_up_crm_client_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
@Data
public class WorkExperienceRequest {
    private long employeeId;
    @JsonProperty("isFresher")
    private boolean isFresher = false;
    @NotBlank(message = "companyName can't be Blank")
    private String previousCompany;
    @NotBlank(message="previousDesignation can't be Blank")
    private String previousDesignation;
    @NotNull
    @DateTimeFormat(pattern = "YYYY-MM-dd")
    private LocalDate fromDate;
    @NotNull
    @DateTimeFormat(pattern = "YYYY-MM-dd")
    private LocalDate toDate;
    @NotBlank
    private long noOfMonths;
    private String jobDescription;
}
