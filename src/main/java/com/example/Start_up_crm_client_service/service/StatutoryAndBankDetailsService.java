package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.StatutoryAndBankDetailsReq;
import com.example.Start_up_crm_client_service.dto.StatutoryAndBankDetailsRes;
import com.example.Start_up_crm_client_service.entity.StatutoryBankDetails;

public interface StatutoryAndBankDetailsService
{
    StatutoryAndBankDetailsRes createStatutoryAndBankDetails(StatutoryAndBankDetailsReq statutoryAndBankDetailsReq );
    StatutoryAndBankDetailsRes  getStatutoryAndBankDetails();
}
