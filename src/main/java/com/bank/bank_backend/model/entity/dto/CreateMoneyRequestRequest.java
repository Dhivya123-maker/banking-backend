package com.bank.bank_backend.model.entity.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateMoneyRequestRequest {
    private String requesteeMobile; // Mobile number of person to request from
    private BigDecimal amount;
    private String description;
}