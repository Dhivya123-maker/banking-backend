package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "BENEFICIARIES")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Beneficiary {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "beneficiary_seq")
    @SequenceGenerator(name = "beneficiary_seq", sequenceName = "BENEFICIARIES_SEQ", allocationSize = 1)
    @Column(name = "BENEFICIARY_ID")
    private Long beneficiaryId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "BENEFICIARY_NAME", nullable = false, length = 100)
    private String beneficiaryName;

    @Column(name = "ACCOUNT_NUMBER", nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "IFSC_CODE", nullable = false, length = 11)
    private String ifscCode;

    @Column(name = "BANK_NAME", length = 100)
    private String bankName;

    @Column(name = "BRANCH_NAME", length = 100)
    private String branchName;

    @Column(name = "MOBILE_NUMBER", length = 15)
    private String mobileNumber;

    @Column(name = "EMAIL", length = 100)
    private String email;

    @Column(name = "NICKNAME", length = 50)
    private String nickname;

    @Column(name = "IS_VERIFIED")
    private Integer isVerified;

    @Column(name = "IS_FAVORITE")
    private Integer isFavorite;

    @Column(name = "BENEFICIARY_TYPE", length = 20)
    private String beneficiaryType;

    @Column(name = "LAST_TRANSACTION_DATE")
    private LocalDateTime lastTransactionDate;

    @Column(name = "TOTAL_TRANSACTIONS")
    private Integer totalTransactions;

    @Column(name = "TOTAL_AMOUNT", precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isVerified == null) {
            isVerified = 0;
        }
        if (isFavorite == null) {
            isFavorite = 0;
        }
        if (beneficiaryType == null) {
            beneficiaryType = "BANK";
        }
        if (totalTransactions == null) {
            totalTransactions = 0;
        }
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}