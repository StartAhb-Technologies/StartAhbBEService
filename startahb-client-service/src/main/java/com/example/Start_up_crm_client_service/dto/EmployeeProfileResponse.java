package com.example.Start_up_crm_client_service.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeProfileResponse {
    private Long id;
    private String employeeId;       // e.g. EMP-1001
    private String fullName;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private String maritalStatus;
    private LocalDate dateOfBirth;
    private String bloodGroup;
    private String designation;
    private String department;
    private LocalDate joiningDate;

    private AddressDto address;
    private EducationDto educationalDetails;
    private CareerDto careerDetails;
    private List<EmergencyContactDto> emergencyContacts;
}