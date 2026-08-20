package com.example.Start_up_crm_client_service.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class StatutoryAndBankDetailsReq
{
    private Long employeeId;
    private String bankName;
    private String accountNumber;
    private String ifsc;
    private String panNumber;
    private String uan;

}
