package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "employee_career")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeCareer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    // Stored as comma-separated string; split on read
    @Column(length = 1000)
    private String skills; // e.g. "Angular,Java,Spring Boot"

    @Column(length = 500)
    private String certifications;

    private String linkedInUrl;
    private String resumeUrl;
}