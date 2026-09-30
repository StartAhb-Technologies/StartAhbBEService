package com.example.Start_up_crm_client_service.entity;

import com.example.Start_up_crm_client_service.enums.MaritalType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "family_info")
@Getter
@Setter
public class FamilyInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Configured as Long
    @Column(nullable = false, unique = true)
    private Long userId;

    private String fatherName;
    private LocalDate fatherDob;
    private String motherName;
    private LocalDate motherDob;
    @Enumerated(EnumType.STRING)
    private MaritalType maritalStatus;
}
