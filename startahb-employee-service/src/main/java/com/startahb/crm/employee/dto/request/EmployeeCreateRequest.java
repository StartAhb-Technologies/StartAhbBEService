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
    private String domainMail;

    // EMPDIR-102 additional profile fields
    private String department;
    private String joiningDate;
    private String accountStatus;
    private Double annualCtc;
    private String panNumber;
    private String workLocation;
    private Long managerId;
    private String managerName;
    private String role;
}
