package com.bank.bank_backend.model.entity.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AddCardRequest {
    private String cardNumber; // 16 digits
    private String cardType; // DEBIT, CREDIT, PREPAID
    private String cardHolderName;
    private String expiryMonth; // MM
    private String expiryYear; // YYYY
    private String cvv; // 3 digits
    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
}