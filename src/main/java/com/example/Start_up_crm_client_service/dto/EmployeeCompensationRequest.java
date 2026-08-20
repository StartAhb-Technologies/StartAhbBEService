package com.example.Start_up_crm_client_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class EmployeeCompensationRequest
{
    @NotNull
    @PositiveOrZero
    private BigDecimal annualCtc;

    @NotNull
    @PositiveOrZero
    private BigDecimal monthlyGross;

    @NotNull
    @PositiveOrZero
    private BigDecimal monthlyNet;

    @NotNull
    private LocalDate nextPayday;
}
