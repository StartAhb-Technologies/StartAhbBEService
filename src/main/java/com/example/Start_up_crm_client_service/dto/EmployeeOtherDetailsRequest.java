package com.example.Start_up_crm_client_service.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeOtherDetailsRequest
{
    private  Long employeeId;
    private String  customerId;
    private String assetId;
    private String clientCode;
}
