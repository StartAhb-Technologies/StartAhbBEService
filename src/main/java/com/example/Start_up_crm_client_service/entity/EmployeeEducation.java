package com.example.Start_up_crm_client_service.entity;

import com.example.Start_up_crm_client_service.enums.StatusEducation;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="employee_education")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeEducation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private long employeeId;
    private String college;
    private String degree;
    private String field;
    private long year;
    @Enumerated(EnumType.STRING)
    private StatusEducation status;
}
