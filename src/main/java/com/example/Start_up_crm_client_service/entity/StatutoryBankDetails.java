package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Statutory_BankDetails")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatutoryBankDetails
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "employee_id", nullable = false)
    private Long employeeId;
    @Column(name = "bank_name", nullable = false)
    private String bankName;
    @Column(name = "account_number", nullable = false)
    private String accountNumber;
    @Column(name = "ifsc", nullable = false)
    private String ifsc;
    @Column(name = "pan_number", nullable = false)
    private String panNumber;
    @Column(name = "uan", nullable = false)
    private String uan;

}
