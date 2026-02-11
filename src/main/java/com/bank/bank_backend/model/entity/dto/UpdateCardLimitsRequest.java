package com.bank.bank_backend.model.entity.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateCardLimitsRequest {
    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
}