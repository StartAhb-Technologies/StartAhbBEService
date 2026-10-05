package com.example.Start_up_crm_client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasicInformationResponse {

    private Long id;

    private String profileImage;

    private String signature;

    private String prefix;

    private String firstName;

    private String middleName;

    private String lastName;

    private String employeeCode;

    private LocalDate dateOfBirth;

    private String gender;

    private String bloodGroup;

    private String nationality;

    private String workEmail;

    private String mobileNumber;

    private String skillType;

    private String biometricId;

    private String clientCode;

    private String companyName;
}