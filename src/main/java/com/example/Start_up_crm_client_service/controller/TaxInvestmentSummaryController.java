package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.TaxInvestmentSummaryRequest;
import com.example.Start_up_crm_client_service.dto.TaxInvestmentSummaryResponse;
import com.example.Start_up_crm_client_service.service.TaxInvestmentSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tax")
@RequiredArgsConstructor
public class TaxInvestmentSummaryController
{
    private final TaxInvestmentSummaryService taxInvestmentSummaryServiceservice;

    @PostMapping("/create")
    public TaxInvestmentSummaryResponse createtaxInvestmentSummary(@RequestBody TaxInvestmentSummaryRequest request)
    {
      return  taxInvestmentSummaryServiceservice.createTaxInvestmentSummary(request);
    }

}
