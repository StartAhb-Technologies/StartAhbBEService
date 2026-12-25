
package com.startahb.crm.employee.controller;

import com.startahb.crm.employee.dto.request.EmployeeCreateRequest;
import com.startahb.crm.employee.dto.response.EmployeeResponse;
import com.startahb.crm.employee.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<Void> createEmployee( @Valid
            @RequestBody EmployeeCreateRequest request) {

        employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
