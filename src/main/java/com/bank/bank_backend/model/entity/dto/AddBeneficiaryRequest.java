package com.bank.bank_backend.model.entity.dto;

import lombok.Data;

@Data
public class AddBeneficiaryRequest {
    private String beneficiaryName;
    private String accountNumber;
    private String ifscCode;
    private String bankName;
    private String branchName;
    private String mobileNumber;
    private String email;
    private String nickname;
    private String beneficiaryType; // BANK, UPI, WALLET
}