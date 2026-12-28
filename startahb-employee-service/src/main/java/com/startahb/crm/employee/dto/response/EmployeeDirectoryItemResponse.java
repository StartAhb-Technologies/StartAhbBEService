package com.startahb.crm.employee.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDirectoryItemResponse {
    private Long id;
    private String empCode;
    private String name;
    private String email;
    private String department;
    private String role;
    private Long managerId;
    private String managerName;
    private String status;
}