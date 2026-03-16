package com.startahb.crm.employee.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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

}
