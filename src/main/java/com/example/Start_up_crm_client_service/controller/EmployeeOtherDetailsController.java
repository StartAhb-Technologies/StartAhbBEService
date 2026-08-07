package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.EmployeeAssetsResponse;
import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsRequest;
import com.example.Start_up_crm_client_service.dto.EmployeeOtherDetailsResponse;
import com.example.Start_up_crm_client_service.entity.EmployeeOtherDetails;
import com.example.Start_up_crm_client_service.service.EmployeeOtherDetailService;
import com.example.Start_up_crm_client_service.service.EmployeeOtherDetailServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee-other-details")
@RequiredArgsConstructor
//@CrossOrigin("*")
public class EmployeeOtherDetailsController
{

    private final EmployeeOtherDetailService employeeOtherDetailService;

    @PostMapping
    public ResponseEntity<EmployeeOtherDetailsResponse> save(@RequestBody EmployeeOtherDetailsRequest request)
    {
        return ResponseEntity.ok(employeeOtherDetailService.save(request));
    }

    @GetMapping
    public ResponseEntity<EmployeeAssetsResponse> get() {
        return ResponseEntity.ok(employeeOtherDetailService.getMyDetails());
    }

    @PutMapping
    public ResponseEntity<EmployeeOtherDetailsResponse> update(
            @RequestBody EmployeeOtherDetailsRequest request) {

        return ResponseEntity.ok(employeeOtherDetailService.update(request));
    }



}
