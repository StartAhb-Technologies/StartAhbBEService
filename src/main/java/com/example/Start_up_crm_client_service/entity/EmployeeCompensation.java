package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee_compensation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeCompensation
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "employee_id", nullable = false, unique = true)
    private Long employeeId;
    @Column(name = "annual_ctc", nullable = false, precision = 12, scale = 2)
    private BigDecimal annualCtc;
    @Column(name = "monthly_gross", nullable = false, precision = 12, scale =2)
    private BigDecimal monthlyGross;
    @Column(name = "monthly_net", nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyNet;
    @Column(name = "next_payday", nullable = false)
    private LocalDate nextPayday;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime  createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

}
