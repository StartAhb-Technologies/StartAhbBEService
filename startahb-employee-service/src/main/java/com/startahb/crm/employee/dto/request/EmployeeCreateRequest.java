package com.startahb.crm.employee.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmployeeCreateRequest {
    @NotNull(message = "userId is required")
    @Positive(message = "userId must be positive")
    private Long userId;

    @NotBlank(message = "Employee name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    private String mobile;
    private String organizationName;

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    private String designation;
    private String organizationId;
    private String domainMail;

    // EMPDIR-102 additional profile fields
    @Positive(message = "departmentId must be positive")
    private Long departmentId;
    private LocalDate joiningDate;

    @Pattern(regexp = "^(?i)(ACTIVE|INACTIVE)?$", message = "accountStatus must be ACTIVE or INACTIVE")
    private String accountStatus;

    @DecimalMin(value = "0.0", inclusive = true, message = "Annual CTC must not be negative")
    private BigDecimal annualCtc;

    @Pattern(regexp = "^(?:[A-Za-z]{5}[0-9]{4}[A-Za-z])?$", message = "PAN must match format ABCDE1234F")
    private String panNumber;

    private String workLocation;

    @Positive(message = "managerId must be positive")
    private Long managerId;

    private String managerName;

    @Pattern(regexp = "^(?i)(EMPLOYEE|HR|MANAGER)?$", message = "role must be EMPLOYEE, HR, or MANAGER")
    private String role;
}
