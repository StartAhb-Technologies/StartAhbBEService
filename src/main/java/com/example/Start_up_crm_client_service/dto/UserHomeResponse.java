package com.example.Start_up_crm_client_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserHomeResponse {

    private Long id;
    private Long employeeId;
    private String firstName;
    private String lastName;
    private Long phoneNumber;
    private String email;
    private String department;
    private String designation;
    private LocalDate joiningDate;
    private String status;
}
