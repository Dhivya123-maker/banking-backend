package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "CARD_TRANSACTIONS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CARD_TXN_ID")
    private Long cardTxnId;

    @Column(name = "CARD_ID", nullable = false)
    private Long cardId;

    @Column(name = "TRANSACTION_ID")
    private Long transactionId;

    @Column(name = "MERCHANT_NAME", length = 200)
    private String merchantName;

    @Column(name = "MERCHANT_CATEGORY", length = 50)
    private String merchantCategory;

    @Column(name = "TRANSACTION_TYPE", nullable = false, length = 20)
    private String transactionType; // PURCHASE, ATM_WITHDRAWAL, REFUND, REVERSAL

    @Column(name = "AMOUNT", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "CURRENCY", length = 3)
    private String currency;

    @Column(name = "TRANSACTION_STATUS", nullable = false, length = 20)
    private String transactionStatus; // SUCCESS, FAILED, PENDING, DECLINED

    @Column(name = "AUTHORIZATION_CODE", length = 50)
    private String authorizationCode;

    @Column(name = "MERCHANT_CITY", length = 100)
    private String merchantCity;

    @Column(name = "MERCHANT_COUNTRY", length = 100)
    private String merchantCountry;

    @Column(name = "TRANSACTION_MODE", length = 20)
    private String transactionMode; // CHIP, SWIPE, CONTACTLESS, ONLINE, ATM

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (currency == null) {
            currency = "INR";
        }
    }
}