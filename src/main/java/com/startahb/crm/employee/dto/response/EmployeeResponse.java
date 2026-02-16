package com.startahb.crm.employee.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {

    private Long id;        // Employee primary key
    private Long userId;

    private String name;
    private String email;
    private String mobileNumber;

    private String organizationName;
    private String employeeId;
    private String designation;
}

