package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(
        name = "payslip_archive",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_employee_slip",
                        columnNames = {"employee_id", "pay_month", "pay_year"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayslipArchive
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;
    @Column(name = "pay_month", nullable = false)
    private Integer payMonth;
    @Column(name = "pay_year", nullable = false)
    private Integer payYear;
    @Column(name = "gross_pay", nullable = false)
    private BigDecimal grossPay;
    @Column(name = "total_deduction", nullable = false)
    private BigDecimal totalDeduction;
    @Column(name = "net_pay", nullable = false)
    private BigDecimal netPay;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayslipStatus status;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

}
