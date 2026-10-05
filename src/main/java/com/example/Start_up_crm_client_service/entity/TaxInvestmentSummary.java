package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "Tax_Investment_Summary",
        uniqueConstraints = {
        @UniqueConstraint(name="invest_usmmery", columnNames = "employee_id")
        })

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxInvestmentSummary
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "employee_id", nullable = false)
    private Long employeeId;
    @Enumerated(EnumType.STRING)
    @Column(name = "tax_Regime", nullable = false)
    private TaxRegime taxRegime;
    @Column(name = "declared_Investments", nullable = false)
    private Long declaredInvestments;
    @Column(name = "estimated_TdsPerMonth", nullable = false)
    private Long estimatedTdsPerMonth;
    @Enumerated(EnumType.STRING)
    @Column(name = "declarationWindowStatus", nullable = false)
    private DeclarationWindowStatus  declarationWindowStatus;

    @ElementCollection
    @CollectionTable(
            name = "investment_breakup",
            joinColumns = @JoinColumn(name = "tax_investment_summary_id")
    )
    private List<InvestmentBreakupItem> investmentBreakup;

}
