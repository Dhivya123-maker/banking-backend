package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ACCOUNTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ACCOUNT_ID")
    private Long accountId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "ACCOUNT_NUMBER", unique = true, nullable = false, length = 16)
    private String accountNumber;

    @Column(name = "ACCOUNT_TYPE", length = 20)
    private String accountType;

    @Column(name = "BALANCE", precision = 18, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "AVAILABLE_BALANCE", precision = 18, scale = 2)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(name = "MINIMUM_BALANCE", precision = 10, scale = 2)
    private BigDecimal minimumBalance = new BigDecimal("1000.00");

    @Column(name = "CURRENCY", length = 3)
    private String currency = "INR";

    @Column(name = "IFSC_CODE", length = 11)
    private String ifscCode = "BANK0000001";

    @Column(name = "BRANCH_CODE", length = 10)
    private String branchCode = "MAIN001";

    @Column(name = "BRANCH_NAME", length = 100)
    private String branchName = "Main Branch";

    @Column(name = "DAILY_WITHDRAWAL_LIMIT", precision = 12, scale = 2)
    private BigDecimal dailyWithdrawalLimit = new BigDecimal("50000.00");

    @Column(name = "DAILY_TRANSFER_LIMIT", precision = 12, scale = 2)
    private BigDecimal dailyTransferLimit = new BigDecimal("100000.00");

    @Column(name = "ACCOUNT_STATUS", length = 20)
    private String accountStatus = "ACTIVE";

    @Column(name = "OPENED_AT")
    private LocalDateTime openedAt;

    @Column(name = "LAST_TRANSACTION")
    private LocalDateTime lastTransaction;

    @Column(name = "CLOSED_AT")
    private LocalDateTime closedAt;

    @PrePersist
    protected void onCreate() {
        openedAt = LocalDateTime.now();
    }
}