package com.example.Start_up_crm_client_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FamilyInfoDto {

    private Long userId;
    private String fatherName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fatherDob;
    private String motherName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate motherDob;
    private String maritalStatus;
    private List<DependentDto> dependents;

}
