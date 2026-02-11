package com.bank.bank_backend.model.entity.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PayQRRequest {
    private String qrCode;
    private BigDecimal amount; // Optional: override amount
    private String mpin;
}