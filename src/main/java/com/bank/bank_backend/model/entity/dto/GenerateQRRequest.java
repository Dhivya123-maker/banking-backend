package com.bank.bank_backend.model.entity.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GenerateQRRequest {
    private String qrType; // PAYMENT, RECEIVE, MERCHANT
    private BigDecimal amount;
    private String merchantName;
    private String merchantUpi;
    private String accountNumber;
    private String ifscCode;
    private Integer expiryMinutes; // Optional: QR code expiry time
}