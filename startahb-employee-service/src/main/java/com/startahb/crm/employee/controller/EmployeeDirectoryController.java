package com.startahb.crm.employee.controller;

import com.startahb.crm.employee.dto.request.UpdateManagerRequest;
import com.startahb.crm.employee.dto.response.EmployeeDirectoryItemResponse;
import com.startahb.crm.employee.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employee-directory")
public class EmployeeDirectoryController {

    private final EmployeeService employeeService;

    @GetMapping("/employees")
    public ResponseEntity<List<EmployeeDirectoryItemResponse>> getEmployees(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Long managerId) {
        return ResponseEntity.ok(employeeService.getDirectoryEmployees(search, role, managerId));
    }

    @PatchMapping("/employees/{id}/manager")
    public ResponseEntity<EmployeeDirectoryItemResponse> updateManager(
            @PathVariable Long id,
            @Valid @RequestBody UpdateManagerRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long performedBy) {
        return ResponseEntity.ok(employeeService.reassignManager(id, request.getManagerId(), performedBy));
    }
}