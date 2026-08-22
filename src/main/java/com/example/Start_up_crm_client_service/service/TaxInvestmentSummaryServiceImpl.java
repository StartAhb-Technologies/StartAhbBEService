package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.TaxInvestmentSummaryRequest;
import com.example.Start_up_crm_client_service.dto.TaxInvestmentSummaryResponse;
import com.example.Start_up_crm_client_service.entity.TaxInvestmentSummary;
import com.example.Start_up_crm_client_service.repository.TaxInvestmentSummaryRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class TaxInvestmentSummaryServiceImpl implements   TaxInvestmentSummaryService
{
    private final TaxInvestmentSummaryRepository repository;

    private Long getCurrentUserId()
    {

        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return principal.getId();

    }
    @Override
    public TaxInvestmentSummaryResponse createTaxInvestmentSummary(TaxInvestmentSummaryRequest request) {

        System.out.println("breakup form  req ="+request.getInvestmentBreakup());
        TaxInvestmentSummary details = TaxInvestmentSummary.builder()
                .employeeId(request.getEmployeeId())
                .taxRegime(request.getTaxRegime())
                .declaredInvestments(request.getDeclaredInvestments())
                .estimatedTdsPerMonth(request.getEstimatedTdsPerMonth())
                .declarationWindowStatus(request.getDeclarationWindowStatus())
                .investmentBreakup(request.getInvestmentBreakup())
                .build();
        System.out.println("breakup in  entity ="+request.getInvestmentBreakup());
        repository.save(details);
        System.out.println("breakup after  save ="+request.getInvestmentBreakup());
        return mapToResponse(details);
    }
    @Override
    @Transactional(readOnly = true)
    public TaxInvestmentSummaryResponse getTaxInvestmentSummary() {
        Long id = getCurrentUserId();
        TaxInvestmentSummary details = repository.findById(id).orElseThrow(()->new RuntimeException("Tax investment summary not found"));
        return mapToResponse(details);
    }
    private TaxInvestmentSummaryResponse  mapToResponse(TaxInvestmentSummary details)
    {
        return TaxInvestmentSummaryResponse.builder()
                .employeeId(details.getEmployeeId())
                .taxRegime(details.getTaxRegime())
                .declaredInvestments(details.getDeclaredInvestments())
                .declarationWindowStatus(details.getDeclarationWindowStatus())
                .estimatedTdsPerMonth(details.getEstimatedTdsPerMonth())
                .investmentBreakup(details.getInvestmentBreakup()!=null
                                   ? new ArrayList<>(details.getInvestmentBreakup())
                                   : new ArrayList<>())
                .build();
    }
}
