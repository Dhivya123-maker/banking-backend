package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "CARDS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CARD_ID")
    private Long cardId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "ACCOUNT_ID", nullable = false)
    private Long accountId;

    @Column(name = "CARD_NUMBER", nullable = false, unique = true, length = 19)
    private String cardNumber;

    @Column(name = "CARD_TYPE", nullable = false, length = 20)
    private String cardType; // DEBIT, CREDIT, PREPAID

    @Column(name = "CARD_HOLDER_NAME", nullable = false, length = 100)
    private String cardHolderName;

    @Column(name = "EXPIRY_DATE", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "CVV_ENCRYPTED", nullable = false)
    private String cvvEncrypted;

    @Column(name = "CARD_STATUS", nullable = false, length = 20)
    private String cardStatus; // ACTIVE, BLOCKED, EXPIRED, LOST, STOLEN, CLOSED

    @Column(name = "IS_PRIMARY")
    private Integer isPrimary; // 1 = Primary, 0 = Secondary

    @Column(name = "DAILY_LIMIT", precision = 15, scale = 2)
    private BigDecimal dailyLimit;

    @Column(name = "MONTHLY_LIMIT", precision = 15, scale = 2)
    private BigDecimal monthlyLimit;

    @Column(name = "ATM_ENABLED")
    private Integer atmEnabled; // 1 = Enabled, 0 = Disabled

    @Column(name = "ONLINE_ENABLED")
    private Integer onlineEnabled;

    @Column(name = "CONTACTLESS_ENABLED")
    private Integer contactlessEnabled;

    @Column(name = "INTERNATIONAL_ENABLED")
    private Integer internationalEnabled;

    @Column(name = "ISSUED_DATE")
    private LocalDate issuedDate;

    @Column(name = "LAST_USED_DATE")
    private LocalDate lastUsedDate;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (issuedDate == null) {
            issuedDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}