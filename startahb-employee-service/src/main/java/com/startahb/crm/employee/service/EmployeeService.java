
package com.startahb.crm.employee.service;

import com.startahb.crm.employee.dto.request.EmployeeCreateRequest;
import com.startahb.crm.employee.dto.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {

    void createEmployee(EmployeeCreateRequest request);

}



