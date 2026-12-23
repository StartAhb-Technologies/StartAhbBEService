package com.startahb.crm.employee.service.impl;

import com.startahb.crm.employee.dto.request.EmployeeCreateRequest;
import com.startahb.crm.employee.entity.Employee;
import com.startahb.crm.employee.repository.EmployeeRepository;
import com.startahb.crm.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    public void createEmployee(EmployeeCreateRequest request) {

        Employee employee = Employee.builder()
                .userId(request.getUserId())
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .organizationName(request.getOrganizationName())
                .employeeId(request.getEmployeeId())
                .designation(request.getDesignation())
                .organizationId(request.getOrganizationId())
                .domainMail(request.getDomainMail())
                .department(request.getDepartment())
                .joiningDate(request.getJoiningDate())
                .accountStatus(
                        request.getAccountStatus() != null && !request.getAccountStatus().isBlank()
                                ? request.getAccountStatus()
                                : "ACTIVE"
                )
                .annualCtc(request.getAnnualCtc())
                .panNumber(request.getPanNumber())
                .workLocation(request.getWorkLocation())
                .managerId(request.getManagerId())
                .managerName(request.getManagerName())
                .role(request.getRole())
                .build();

        employeeRepository.save(employee);
    }
}
