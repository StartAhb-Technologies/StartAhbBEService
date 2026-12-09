package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.EmployeeCompensationRequest;
import com.example.Start_up_crm_client_service.dto.EmployeeCompensationResponse;
import com.example.Start_up_crm_client_service.dto.UserDto;
import com.example.Start_up_crm_client_service.entity.EmployeeCompensation;
import com.example.Start_up_crm_client_service.feign.AuthServiceClient;
import com.example.Start_up_crm_client_service.repository.EmployeeCompensationRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.AllArgsConstructor;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@AllArgsConstructor
public class EmployeeCompensationServiceImpl implements EmployeeCompensationService {
        private EmployeeCompensationRepository repo;

        // gives the object of valid user

        private Long getCurrentUserId() {

                JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getPrincipal();

                return principal.getId();

        }

    @Override
    public EmployeeCompensationResponse getCurrentEmployeeCompensation() {
        Long employeeId = getCurrentUserId();

        System.out.println(
                "EMPLOYEE ID FROM TOKEN: " + employeeId
        );
        EmployeeCompensation compensation =
                repo.findByEmployeeId(employeeId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Compensation details not found for employee: " + employeeId
                                ));


        return mapToResponse(compensation);
    }

        private EmployeeCompensationResponse mapToResponse(
                        EmployeeCompensation compensation) {

                return EmployeeCompensationResponse.builder()
                                .employeeId(compensation.getEmployeeId())
                                .annualCtc(compensation.getAnnualCtc())
                                .currentMonthlyGross(compensation.getMonthlyGross())
                                .currentMonthlyNetPay(compensation.getMonthlyNet())
                                .nextPayday(compensation.getNextPayday())
                                .build();
        }
}
