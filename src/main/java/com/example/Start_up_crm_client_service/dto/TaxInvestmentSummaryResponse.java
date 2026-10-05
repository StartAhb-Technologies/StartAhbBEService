package com.example.Start_up_crm_client_service.dto;


import com.example.Start_up_crm_client_service.entity.DeclarationWindowStatus;
import com.example.Start_up_crm_client_service.entity.InvestmentBreakupItem;
import com.example.Start_up_crm_client_service.entity.TaxRegime;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder
public class TaxInvestmentSummaryResponse
{
    private Long employeeId;
    private TaxRegime taxRegime;
    private Long declaredInvestments;
    private Long estimatedTdsPerMonth;
    private DeclarationWindowStatus declarationWindowStatus;
    private List<InvestmentBreakupItem> investmentBreakup;


}
