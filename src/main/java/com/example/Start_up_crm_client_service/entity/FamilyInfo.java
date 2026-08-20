package com.example.Start_up_crm_client_service.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "family_info")
@Setter
@Getter
@JsonIgnoreProperties({"dependents"})
public class FamilyInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private Long userId;
    private String fatherName;
    private LocalDate fatherDob;
    private String motherName;
    private LocalDate motherDob;
    private String maritalStatus;

    @OneToMany(mappedBy = "familyInfo", cascade = CascadeType.ALL, orphanRemoval = true,  fetch = FetchType.EAGER)
    @ToString.Exclude
    private List<Dependent> dependents = new ArrayList<>();

    public void addDependent(Dependent dependent) {
        dependents.add(dependent);
        dependent.setFamilyInfo(this);
    }
}
