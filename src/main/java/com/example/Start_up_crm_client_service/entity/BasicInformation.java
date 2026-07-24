package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "employee_basic_information")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasicInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ===========================
    // Profile
    // ===========================

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String profileImage;

    @Column(name="user_id",unique=true)
    private Long userId;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String signature;

    // ===========================
    // Employee Details
    // ===========================

    private String prefix;

    @Column(nullable = false)
    private String firstName;

    private String middleName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String employeeCode;

    private LocalDate dateOfBirth;

    private String gender;

    private String bloodGroup;

    private String nationality;

    @Column(nullable = false, unique = true)
    private String workEmail;

    private String mobileNumber;

    private String skillType;

    private String biometricId;

    // ===========================
    // Tenant Information
    // ===========================

    private String clientCode;

    private String companyName;

}