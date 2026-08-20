package com.example.Start_up_crm_client_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DependentDto {

    private String dependentName;
    private String dependentRelation;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dependentDob;
    private String dependentGender;
    private String dependentRemarks;

}
