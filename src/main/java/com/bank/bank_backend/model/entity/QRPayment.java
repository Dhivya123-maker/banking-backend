package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "QR_PAYMENTS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QRPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "qr_payment_seq")
    @SequenceGenerator(name = "qr_payment_seq", sequenceName = "QR_PAYMENTS_SEQ", allocationSize = 1)
    @Column(name = "QR_PAYMENT_ID")
    private Long qrPaymentId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "QR_CODE", nullable = false, length = 500)
    private String qrCode;

    @Column(name = "QR_TYPE", length = 20)
    private String qrType;

    @Column(name = "AMOUNT", precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "MERCHANT_NAME", length = 200)
    private String merchantName;

    @Column(name = "MERCHANT_UPI", length = 100)
    private String merchantUpi;

    @Column(name = "ACCOUNT_NUMBER", length = 20)
    private String accountNumber;

    @Column(name = "IFSC_CODE", length = 11)
    private String ifscCode;

    @Column(name = "TRANSACTION_ID")
    private Long transactionId;

    @Column(name = "PAYMENT_STATUS", length = 20)
    private String paymentStatus;

    @Lob
    @Column(name = "QR_DATA")
    private String qrData;

    @Column(name = "IS_EXPIRED")
    private Integer isExpired;

    @Column(name = "EXPIRES_AT")
    private LocalDateTime expiresAt;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "COMPLETED_AT")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (qrType == null) {
            qrType = "PAYMENT";
        }
        if (paymentStatus == null) {
            paymentStatus = "PENDING";
        }
        if (isExpired == null) {
            isExpired = 0;
        }
    }
}