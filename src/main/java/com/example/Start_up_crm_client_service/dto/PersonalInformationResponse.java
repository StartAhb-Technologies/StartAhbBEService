package com.example.Start_up_crm_client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalInformationResponse {

    private Long userId;

    // ================= Employee Profile =================

    private String firstName;

    private String lastName;

    private String designation;

    // ================= Identification Details =================

    private String panNumber;

    private String aadhaarNumber;

    private String passportNumber;

    private LocalDate passportExpiryDate;

    private String drivingLicenseNumber;

    private LocalDate drivingLicenseExpiryDate;

    // ================= Contact Details =================

    private String personalEmail;

    private String emergencyContactName;

    private String emergencyContactNumber;

    private String relationship;

    private String isdCode;

    // ================= Present Residence =================

    private String currentAddress;

    private String country;

    private String state;
}