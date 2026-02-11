package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TRANSACTIONS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TRANSACTION_ID")
    private Long transactionId;

    @Column(name = "ACCOUNT_ID", nullable = false)
    private Long accountId;

    @Column(name = "TRANSACTION_TYPE", nullable = false, length = 20)
    private String transactionType; // DEBIT, CREDIT, TRANSFER

    @Column(name = "AMOUNT", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "BALANCE_BEFORE", precision = 18, scale = 2)
    private BigDecimal balanceBefore;

    @Column(name = "BALANCE_AFTER", precision = 18, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "REFERENCE_NUMBER", nullable = false, length = 50)
    private String referenceNumber;

    @Column(name = "BENEFICIARY_ACCOUNT", length = 16)
    private String beneficiaryAccount;

    @Column(name = "BENEFICIARY_NAME", length = 100)
    private String beneficiaryName;

    @Column(name = "DESCRIPTION", length = 500)
    private String description;

    @Column(name = "REMARKS", length = 1000)
    private String remarks;

    @Column(name = "STATUS", length = 20)
    private String status; // PENDING, SUCCESS, FAILED

    @Column(name = "FAILURE_REASON", length = 500)
    private String failureReason;

    @Column(name = "CHANNEL", length = 20)
    private String channel; // WEB, MOBILE, ATM

    @Column(name = "IP_ADDRESS", length = 50)
    private String ipAddress;

    @Column(name = "DEVICE_ID", length = 100)
    private String deviceId;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "PROCESSED_AT")
    private LocalDateTime processedAt;

    @Column(name = "COMPLETED_AT")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}