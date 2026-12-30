
package com.startahb.crm.employee.service;

import com.startahb.crm.employee.dto.request.EmployeeCreateRequest;
import com.startahb.crm.employee.dto.response.EmployeeDirectoryItemResponse;

import java.util.List;
import com.startahb.crm.employee.dto.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {

    void createEmployee(EmployeeCreateRequest request);
    List<EmployeeDirectoryItemResponse> getDirectoryEmployees(String search, String role, Long managerId);

    EmployeeDirectoryItemResponse reassignManager(Long employeeId, Long newManagerId, Long performedBy);

}



