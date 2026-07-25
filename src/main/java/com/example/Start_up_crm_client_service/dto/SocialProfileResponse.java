package com.example.Start_up_crm_client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialProfileResponse {

    private Long id;

    private Long employeeId;
    private String employeeCode;
    private String employeeName;

    private String company;
    private String department;

    private String about;

    private String prefix;
    private String firstName;
    private String middleName;
    private String lastName;

    private String signature;

    private String workCompany;
    private String designation;
    private String experience;

    private String education;
    private String qualification;
    private String passingYear;

    private String hobbies;
}