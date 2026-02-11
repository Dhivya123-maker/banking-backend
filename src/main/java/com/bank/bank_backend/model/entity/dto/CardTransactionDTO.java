package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CardTransactionDTO {
    private Long cardTxnId;
    private Long cardId;
    private String merchantName;
    private String merchantCategory;
    private String transactionType;
    private BigDecimal amount;
    private String currency;
    private String transactionStatus;
    private String authorizationCode;
    private String merchantCity;
    private String merchantCountry;
    private String transactionMode;
    private LocalDateTime createdAt;
}