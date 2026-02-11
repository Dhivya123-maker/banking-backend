package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class CardDTO {
    private Long cardId;
    private String cardNumber; // Masked: **** **** **** 1234
    private String cardType; // DEBIT, CREDIT, PREPAID
    private String cardHolderName;
    private String expiryDate; // MM/YY format
    private String cardStatus;
    private Boolean isPrimary;
    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
    private Boolean atmEnabled;
    private Boolean onlineEnabled;
    private Boolean contactlessEnabled;
    private Boolean internationalEnabled;
    private LocalDate issuedDate;
    private LocalDate lastUsedDate;
    private String cardBrand; // VISA, MASTERCARD, RUPAY
}