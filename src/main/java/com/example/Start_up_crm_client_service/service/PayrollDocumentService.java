package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PayrollDocumentResponse;

import com.example.Start_up_crm_client_service.dto.PayrollFilePayload;
import org.springframework.web.multipart.MultipartFile;

public interface PayrollDocumentService
{
    PayrollDocumentResponse uploadPayslip(String id, MultipartFile file);
    PayrollFilePayload getPayrollForDownload(Long id);
}
