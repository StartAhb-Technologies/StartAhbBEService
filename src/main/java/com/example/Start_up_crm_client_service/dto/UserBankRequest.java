package com.example.Start_up_crm_client_service.dto;

import lombok.Data;

@Data
public class UserBankRequest {
    private BankDetail salaryBank;
    private ReimbursementBankDetail reimbursementBank;

    @Data
    public static class BankDetail {
        private String payMode;
        private String bankName;
        private String branchName;
        private String ifscCode;
        private String accountNumber;
    }

    @Data
    public static class ReimbursementBankDetail {
        private boolean sameAsSalary;
        private String payMode;
        private String bankName;
        private String branchName;
        private String ifscCode;
        private String accountNumber;
    }
}
