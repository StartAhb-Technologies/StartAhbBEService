package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.entity.PayslipStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class PayslipArchiveResponse
{
    private Long id;

    private  Long employeeId;

    private String month;

    private Integer year;

    private BigDecimal grossPay;

    private BigDecimal totalDeductions;

    private BigDecimal netPay;

    private PayslipStatus status;

}
