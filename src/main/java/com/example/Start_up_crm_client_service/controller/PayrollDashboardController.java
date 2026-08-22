package com.example.Start_up_crm_client_service.controller;


import com.example.Start_up_crm_client_service.dto.PayrollDashboardResponse;
import com.example.Start_up_crm_client_service.service.PayrollDashboarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/payroll")
@RequiredArgsConstructor
public class PayrollDashboardController
{
    private  final PayrollDashboarService payrollDashboarService;


    @GetMapping("/dashboard")
    public ResponseEntity<PayrollDashboardResponse> getDashboard()
    {
        return ResponseEntity.ok(payrollDashboarService.payrollDashboarService());

    }






}
