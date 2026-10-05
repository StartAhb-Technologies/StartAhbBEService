package com.example.Start_up_crm_client_service.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ValueGenerationType;

import java.time.LocalDate;
@Entity
@Table(name="work_experience")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkExperience {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private long employeeId;
    @Column(name="is_fresher")
    private boolean isFresher;
    private String previousCompany;
    private String previousDesignation;
    private LocalDate fromDate;
    private LocalDate toDate;
    private long noOfMonths;
    private String jobDescription;
    private long totalMonths;
    private long totalYears;

}
