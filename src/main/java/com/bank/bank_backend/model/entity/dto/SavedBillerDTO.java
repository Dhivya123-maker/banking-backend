package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class SavedBillerDTO {
    private Long savedBillerId;
    private Long billerId;
    private String billerName;
    private String billerCategory;
    private String billerCode;
    private String nickname;
    private String consumerNumber;
    private Boolean isAutopayEnabled;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private LocalDateTime createdAt;
}