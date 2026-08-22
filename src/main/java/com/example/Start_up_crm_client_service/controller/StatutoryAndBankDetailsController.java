package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.StatutoryAndBankDetailsReq;
import com.example.Start_up_crm_client_service.dto.StatutoryAndBankDetailsRes;
import com.example.Start_up_crm_client_service.service.StatutoryAndBankDetailsService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bankdetails")
@RequiredArgsConstructor
public class StatutoryAndBankDetailsController
{
    private  final StatutoryAndBankDetailsService service;

    @PostMapping("/create")
    public ResponseEntity<StatutoryAndBankDetailsRes> create(@RequestBody StatutoryAndBankDetailsReq req)
    {
        return ResponseEntity.ok(service.createStatutoryAndBankDetails(req));
    }



}
