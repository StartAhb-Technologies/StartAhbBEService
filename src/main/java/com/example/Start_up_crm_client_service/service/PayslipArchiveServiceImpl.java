package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PayslipArchiveRequest;
import com.example.Start_up_crm_client_service.dto.PayslipArchiveResponse;
import com.example.Start_up_crm_client_service.entity.PayslipArchive;
import com.example.Start_up_crm_client_service.repository.PayslipArchiveRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.awt.print.Pageable;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@AllArgsConstructor
@Service
public class PayslipArchiveServiceImpl implements  PayslipArchiveService
{

    private final PayslipArchiveRepository repository;

    private Long getCurrentUserId()
    {

        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return principal.getId();

    }

    @Override
    public List<PayslipArchiveResponse> getLast12Months() {
        Long employeeId = getCurrentUserId();
        List<PayslipArchive> payslips =
                repository.findPayslips(
                        employeeId,
                         PageRequest.of(0,12)


                );
        return payslips.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public PayslipArchiveResponse getPayslip() {
        Long id = getCurrentUserId();
        PayslipArchive payslip = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payslip not found"));
        return mapToResponse(payslip);
    }

    @Override
    public PayslipArchiveResponse createPayslip(PayslipArchiveRequest request) {

        PayslipArchive payslip = PayslipArchive.builder()
                .employeeId(request.getEmployeeId())
                .payMonth(request.getPayMonth())
                .payYear(request.getPayYear())
                .grossPay(request.getGrossPay())
                .totalDeduction(request.getTotalDeductions())
                .netPay(request.getNetPay())
                .status(request.getStatus())
                .createdAt(LocalDateTime.now())
                .build();

        PayslipArchive saved =
                repository.save(payslip);

        return mapToResponse(saved);

    }

    private PayslipArchiveResponse mapToResponse(PayslipArchive payslip)
    {
        String monthName= Month.of(payslip.getPayMonth())
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        return PayslipArchiveResponse.builder()
                .id(payslip.getId())
                .employeeId(payslip.getEmployeeId())
                .month(monthName)
                .year(payslip.getPayYear())
                .grossPay(payslip.getGrossPay())
                .totalDeductions(payslip.getTotalDeduction())
                .netPay(payslip.getNetPay())
                .status(payslip.getStatus())
                .build();

    }

}
