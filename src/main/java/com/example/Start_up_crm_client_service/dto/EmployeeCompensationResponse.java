package com.example.Start_up_crm_client_service.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
public class EmployeeCompensationResponse
{

    private Long employeeId;

    private BigDecimal annualCtc;

    private BigDecimal currentMonthlyGross;

    private BigDecimal currentMonthlyNetPay;

    private LocalDate nextPayday;
}
