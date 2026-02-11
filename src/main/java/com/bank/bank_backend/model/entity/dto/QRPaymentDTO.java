package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class QRPaymentDTO {
    private Long qrPaymentId;
    private String qrCode;
    private String qrType;
    private BigDecimal amount;
    private String merchantName;
    private String merchantUpi;
    private String accountNumber;
    private String ifscCode;
    private Long transactionId;
    private String paymentStatus;
    private String qrData;
    private Boolean isExpired;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}