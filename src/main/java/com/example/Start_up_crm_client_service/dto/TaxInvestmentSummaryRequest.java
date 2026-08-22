package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.entity.DeclarationWindowStatus;
import com.example.Start_up_crm_client_service.entity.InvestmentBreakupItem;
import com.example.Start_up_crm_client_service.entity.TaxRegime;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class TaxInvestmentSummaryRequest
{
    private Long EmployeeId;
    private TaxRegime taxRegime;
    private Long declaredInvestments;
    private Long estimatedTdsPerMonth;
    private DeclarationWindowStatus  declarationWindowStatus;
    private List<InvestmentBreakupItem> investmentBreakup;

}
