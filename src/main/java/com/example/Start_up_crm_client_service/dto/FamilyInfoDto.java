package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.enums.MaritalType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FamilyInfoDto {

    private Long userId;
    private String fatherName;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fatherDob;
    private String motherName;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate motherDob;
    private MaritalType maritalStatus;

}
