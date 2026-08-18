package com.example.Start_up_crm_client_service.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UserBankResponse {
    private Long userId;
    private BankDetail salaryBank;
    private ReimbursementBankDetail reimbursementBank;

    @Data
    @Builder
    public static class BankDetail {
        private String payMode;
        private String bankName;
        private String branchName;
        private String ifscCode;
        private String accountNumber;
    }

    @Data
    @Builder
    public static class ReimbursementBankDetail {
        private boolean sameAsSalary;
        private String payMode;
        private String bankName;
        private String branchName;
        private String ifscCode;
        private String accountNumber;
    }
}
