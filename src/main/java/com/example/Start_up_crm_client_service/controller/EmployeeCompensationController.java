package com.example.Start_up_crm_client_service.controller;


import com.example.Start_up_crm_client_service.dto.EmployeeCompensationResponse;
import com.example.Start_up_crm_client_service.service.EmployeeCompensationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/employee-compensation")
@RequiredArgsConstructor
public class EmployeeCompensationController
{

    private final EmployeeCompensationService employeeCompensationService;
    @GetMapping
    public ResponseEntity<EmployeeCompensationResponse> getCompensation()
    {
        return  ResponseEntity.ok(employeeCompensationService.getCurrentEmployeeCompensation()) ;
    }

}
