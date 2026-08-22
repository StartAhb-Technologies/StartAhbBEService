package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.PayslipArchiveRequest;
import com.example.Start_up_crm_client_service.dto.PayslipArchiveResponse;
import com.example.Start_up_crm_client_service.service.PayslipArchiveService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll/payslips")
@RequiredArgsConstructor
public class PayslipArchiveController

{
    private final PayslipArchiveService payslipArchiveService;

    @GetMapping("/archive")
    public ResponseEntity<List<PayslipArchiveResponse>>  getLast12Months()
    {
        return ResponseEntity.ok(payslipArchiveService.getLast12Months());
    }

    @GetMapping
    public ResponseEntity<PayslipArchiveResponse> getPayslip()
    {
        return ResponseEntity.ok(payslipArchiveService.getPayslip());
    }

    @PostMapping
    public ResponseEntity<PayslipArchiveResponse> createPayslip(@RequestBody PayslipArchiveRequest request)
    {
        return ResponseEntity.ok(payslipArchiveService.createPayslip(request));
    }


}
