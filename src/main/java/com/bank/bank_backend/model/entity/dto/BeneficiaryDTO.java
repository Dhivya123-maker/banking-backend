package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BeneficiaryDTO {
    private Long beneficiaryId;
    private String beneficiaryName;
    private String accountNumber;
    private String ifscCode;
    private String bankName;
    private String branchName;
    private String mobileNumber;
    private String email;
    private String nickname;
    private Boolean isVerified;
    private Boolean isFavorite;
    private String beneficiaryType;
    private LocalDateTime lastTransactionDate;
    private Integer totalTransactions;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}
