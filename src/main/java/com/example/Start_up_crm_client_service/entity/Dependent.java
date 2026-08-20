package com.example.Start_up_crm_client_service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDate;
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "dependents")
@Data
public class Dependent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String dependentName;
    private String dependentRelation;
    private LocalDate dependentDob;
    private String dependentGender;
    private String dependentRemarks;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "family_info_id", nullable = false)
    private FamilyInfo familyInfo;

}
