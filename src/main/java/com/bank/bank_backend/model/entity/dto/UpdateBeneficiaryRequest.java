package com.bank.bank_backend.model.entity.dto;

import lombok.Data;

@Data
public class UpdateBeneficiaryRequest {
    private String beneficiaryName;
    private String mobileNumber;
    private String email;
    private String nickname;
}