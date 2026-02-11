package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "BILL_PAYMENTS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bill_payment_seq")
    @SequenceGenerator(name = "bill_payment_seq", sequenceName = "BILL_PAYMENTS_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long paymentId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "BILLER_ID", nullable = false)
    private Long billerId;

    @Column(name = "ACCOUNT_ID", nullable = false)
    private Long accountId;

    @Column(name = "CONSUMER_NUMBER", nullable = false, length = 100)
    private String consumerNumber;

    @Column(name = "AMOUNT", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "PAYMENT_STATUS", nullable = false, length = 20)
    private String paymentStatus;

    @Column(name = "TRANSACTION_ID")
    private Long transactionId;

    @Column(name = "BILL_MONTH", length = 20)
    private String billMonth;

    @Column(name = "BILL_YEAR")
    private Integer billYear;

    @Column(name = "DUE_DATE")
    private LocalDate dueDate;

    @Column(name = "PAID_DATE")
    private LocalDateTime paidDate;

    @Column(name = "REFERENCE_NUMBER", length = 100)
    private String referenceNumber;

    @Column(name = "CONFIRMATION_NUMBER", length = 100)
    private String confirmationNumber;

    @Column(name = "PAYMENT_MODE", length = 20)
    private String paymentMode;

    @Column(name = "REMARKS", length = 500)
    private String remarks;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (paymentMode == null) {
            paymentMode = "ONLINE";
        }
        if (paymentStatus == null) {
            paymentStatus = "PENDING";
        }
    }
}