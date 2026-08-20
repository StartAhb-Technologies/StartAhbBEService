package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentBreakupItem
{  @Enumerated(EnumType.STRING)
   @Column(name = "section", nullable = false)
   private InvestmentSection section;
   @Column(name = "amount", nullable = false)
   private Long amount;
}
