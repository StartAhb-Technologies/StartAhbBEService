package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.TaxInvestmentSummaryRequest;
import com.example.Start_up_crm_client_service.dto.TaxInvestmentSummaryResponse;

public interface TaxInvestmentSummaryService
{
    TaxInvestmentSummaryResponse createTaxInvestmentSummary(TaxInvestmentSummaryRequest taxInvestmentSummaryRequest);
    TaxInvestmentSummaryResponse getTaxInvestmentSummary();


}
