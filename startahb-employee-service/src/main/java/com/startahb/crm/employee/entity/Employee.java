package com.startahb.crm.employee.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // reference to user-service
    @Column(nullable = false, unique = true)
    private Long userId;

    private String name;
    private String email;
    private String mobile;

    // employee-specific
    private String organizationName;
    private String designation;
    private String employeeId;
    private String organizationId;
    private String domainMail;

    // EMPDIR-102 additional profile fields

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    private LocalDate joiningDate;
    private String accountStatus;

    @Column(precision = 15, scale = 2)
    private BigDecimal annualCtc;

    private String panNumber;
    private String workLocation;

    @Column(name = "manager_id")
    private Long managerId;

    private String managerName;

    @Column(nullable = false)
    private String role; // EMPLOYEE, HR, MANAGER, ADMIN
}