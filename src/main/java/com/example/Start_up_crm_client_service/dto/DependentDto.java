package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.enums.DependentGender;
import com.example.Start_up_crm_client_service.enums.DependentRelation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DependentDto {
    private Long userId;
    private String dependentName;
    private DependentRelation dependentRelation;
    private LocalDate dependentDob;
    private DependentGender dependentGender;
    private String dependentRemarks;

}
