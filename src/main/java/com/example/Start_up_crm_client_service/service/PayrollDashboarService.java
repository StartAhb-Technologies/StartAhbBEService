package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PayrollDashboarService
{
    private final EmployeeCompensationService employeeCompensationServiceservice;
    private final PayslipArchiveService payslipArchiveServiceservice;
//    private  final StatutoryAndBankDetailsService statutoryAndBankDetailsServiceservice;
    private final TaxInvestmentSummaryService taxInvestmentSummaryServiceservice;


    public PayrollDashboardResponse payrollDashboarService()
    {
        EmployeeCompensationResponse compensation= employeeCompensationServiceservice.getCurrentEmployeeCompensation();
        List<PayslipArchiveResponse>  payslips= payslipArchiveServiceservice.getLast12Months();
//        StatutoryAndBankDetailsRes statutoryAndBankDetails= statutoryAndBankDetailsServiceservice.getStatutoryAndBankDetails();
        TaxInvestmentSummaryResponse taxInvestmentSummary= taxInvestmentSummaryServiceservice.getTaxInvestmentSummary();





        return PayrollDashboardResponse.builder()
                .compensation(compensation)
                .payslips(payslips)
//                .statutoryAndBankDetails(statutoryAndBankDetails)
                .taxInvestmentSummary(taxInvestmentSummary)
                .build();
    }
}
