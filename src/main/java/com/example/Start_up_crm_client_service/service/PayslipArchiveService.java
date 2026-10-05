package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PayslipArchiveRequest;
import com.example.Start_up_crm_client_service.dto.PayslipArchiveResponse;

import java.util.List;

public interface PayslipArchiveService
{
    List<PayslipArchiveResponse> getLast12Months();

    PayslipArchiveResponse getPayslip();

    PayslipArchiveResponse createPayslip(PayslipArchiveRequest request);
}
