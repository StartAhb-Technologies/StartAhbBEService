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
        EmployeeCompensationResponse compensation = null;
        try {
            compensation = employeeCompensationServiceservice.getCurrentEmployeeCompensation();
        } catch (RuntimeException ignored) {
            // Return empty section instead of failing the whole dashboard when compensation is not configured yet
        }

        List<PayslipArchiveResponse> payslips = payslipArchiveServiceservice.getLast12Months();

        TaxInvestmentSummaryResponse taxInvestmentSummary = null;
        try {
            taxInvestmentSummary = taxInvestmentSummaryServiceservice.getTaxInvestmentSummary();
        } catch (RuntimeException ignored) {
            // Return empty section instead of failing the whole dashboard when tax summary is not configured yet
        }

        return PayrollDashboardResponse.builder()
                .compensation(compensation)
                .payslips(payslips)
                .taxInvestmentSummary(taxInvestmentSummary)
                .build();
    }
}
