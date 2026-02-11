package com.bank.bank_backend.model.entity.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PayBillRequest {
    private Long billerId;
    private String consumerNumber;
    private BigDecimal amount;
    private String billMonth;
    private Integer billYear;
    private String mpin;
    private Boolean saveBiller;
    private String nickname;
}