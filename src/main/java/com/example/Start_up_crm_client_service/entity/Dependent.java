package com.example.Start_up_crm_client_service.entity;

import com.example.Start_up_crm_client_service.enums.DependentGender;
import com.example.Start_up_crm_client_service.enums.DependentRelation;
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
    private Long userId;
    private String dependentName;
    private DependentRelation dependentRelation;
    private LocalDate dependentDob;
    private DependentGender dependentGender;
    private String dependentRemarks;
}
