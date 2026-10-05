package com.example.Start_up_crm_client_service.dto;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class PayrollDashboardResponse
{
    private EmployeeCompensationResponse compensation;
    private List<PayslipArchiveResponse> payslips;
    private StatutoryAndBankDetailsRes statutoryAndBankDetails;
    private TaxInvestmentSummaryResponse taxInvestmentSummary;
}
