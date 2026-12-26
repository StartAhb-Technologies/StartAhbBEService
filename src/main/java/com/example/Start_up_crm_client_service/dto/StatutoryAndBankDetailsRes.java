package com.example.Start_up_crm_client_service.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class StatutoryAndBankDetailsRes
{
    private Long id;
    private  Long employeeId;
    private String bankName;
    private String accountNumber;
    private String ifsc;
    private String panNumber;
    private String uan;
}
