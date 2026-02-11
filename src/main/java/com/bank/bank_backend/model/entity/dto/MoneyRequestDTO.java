package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class MoneyRequestDTO {
    private Long requestId;
    private Long requesterId;
    private String requesterName;
    private String requesterMobile;
    private Long requesteeId;
    private String requesteeName;
    private String requesteeMobile;
    private BigDecimal amount;
    private String description;
    private String status;
    private Long transactionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime expiresAt;
    private String requestType; // "SENT" or "RECEIVED"
}