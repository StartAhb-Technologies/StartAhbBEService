package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.StatutoryAndBankDetailsReq;
import com.example.Start_up_crm_client_service.dto.StatutoryAndBankDetailsRes;
import com.example.Start_up_crm_client_service.entity.StatutoryBankDetails;
import com.example.Start_up_crm_client_service.repository.StatutoryAndBankDetailsRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatutoryAndBankDetailsServiceImpl implements  StatutoryAndBankDetailsService
{

    private final StatutoryAndBankDetailsRepository repository;
    private Long getCurrentUserId()
    {

        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return principal.getId();

    }



    @Override
    public StatutoryAndBankDetailsRes createStatutoryAndBankDetails(StatutoryAndBankDetailsReq request) {
        StatutoryBankDetails details = StatutoryBankDetails.builder()
                .employeeId(request.getEmployeeId())
                .bankName(request.getBankName())
                .accountNumber(request.getAccountNumber())
                .ifsc(request.getIfsc())
                .panNumber(request.getPanNumber())
                .uan(request.getUan())
                .build();

        StatutoryBankDetails saved= repository.save(details);
        return mapToResponse(saved);


    }

    @Override
    public StatutoryAndBankDetailsRes getStatutoryAndBankDetails()
    {
        Long id = getCurrentUserId();
        StatutoryBankDetails details = repository.findById(id).orElseThrow(()->new RuntimeException("Bank details not found "));
        return mapToResponse(details);
    }


    private StatutoryAndBankDetailsRes mapToResponse(StatutoryBankDetails details)
    {
        return StatutoryAndBankDetailsRes.builder()
                .employeeId(details.getEmployeeId())
                .bankName(details.getBankName())
                .accountNumber(details.getAccountNumber())
                .ifsc(details.getIfsc())
                .panNumber(details.getPanNumber())
                .uan(details.getUan())
                .build();



    }
}
