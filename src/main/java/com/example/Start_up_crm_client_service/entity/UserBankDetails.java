package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_bank_details")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBankDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId; // from JWT

    private String salaryPayMode;
    private String salaryBankName;
    private String salaryBranchName;
    private String salaryIfscCode;
    private String salaryAccountNumber;

    private boolean reimbursementSameAsSalary;
    private String reimbursementPayMode;
    private String reimbursementBankName;
    private String reimbursementBranchName;
    private String reimbursementIfscCode;
    private String reimbursementAccountNumber;
}
