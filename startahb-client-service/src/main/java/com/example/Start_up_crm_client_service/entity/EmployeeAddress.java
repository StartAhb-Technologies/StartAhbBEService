package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employee_addresses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    private String line1;
    private String line2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
}