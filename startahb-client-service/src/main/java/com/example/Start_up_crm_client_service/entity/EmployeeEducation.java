package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employee_education")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeEducation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    private String highestQualification;
    private String specialization;
    private String university;
    private Integer passedOutYear;
}