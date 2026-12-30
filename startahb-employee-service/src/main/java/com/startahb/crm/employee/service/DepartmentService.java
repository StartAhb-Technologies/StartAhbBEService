package com.startahb.crm.employee.service;

import com.startahb.crm.employee.dto.response.DepartmentResponse;
import com.startahb.crm.employee.entity.Department;

import java.util.List;

public interface DepartmentService {

    DepartmentResponse createDepartment(String name);

    List<DepartmentResponse> getAllDepartments();

    DepartmentResponse getDepartmentById(Long id);

    Department getDepartmentEntityById(Long id);
}
