package com.bank.bank_backend.model.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private Long transactionId;
    private String transactionRef;
    private String transactionType;
    private BigDecimal amount;
    private String description;
    private String status;
    private LocalDateTime createdAt;
    private String fromAccountNumber;
    private String toAccountNumber;
}