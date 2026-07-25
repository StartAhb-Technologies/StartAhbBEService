package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "family_info")
@Data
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
    private String maritalStatus;

    @OneToMany(mappedBy = "familyInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Dependent> dependents = new ArrayList<>();

    public void addDependent(Dependent dependent) {
        dependents.add(dependent);
        dependent.setFamilyInfo(this);
    }
}
