package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class BillPaymentDTO {
    private Long paymentId;
    private Long billerId;
    private String billerName;
    private String billerCategory;
    private String consumerNumber;
    private BigDecimal amount;
    private String paymentStatus;
    private Long transactionId;
    private String billMonth;
    private Integer billYear;
    private LocalDate dueDate;
    private LocalDateTime paidDate;
    private String referenceNumber;
    private String confirmationNumber;
    private String paymentMode;
    private String remarks;
    private LocalDateTime createdAt;
}