package com.startahb.crm.employee.dto.request;

import lombok.Data;

@Data
public class EmployeeCreateRequest {

    private Long userId;
    private String name;
    private String email;
    private String mobile;

    private String organizationName;
    private String employeeId;
    private String designation;
    private String organizationId;
}
