package com.example.Start_up_crm_client_service.dto;

import com.example.Start_up_crm_client_service.entity.PayslipStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
public class PayslipArchiveRequest
{

    private Long employeeId;
    private  Integer payMonth;
    private  Integer payYear;
    private BigDecimal grossPay;
    private BigDecimal totalDeductions;
    private BigDecimal netPay;
    private PayslipStatus status;

}
