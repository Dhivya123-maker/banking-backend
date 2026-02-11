package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class BillerDTO {
    private Long billerId;
    private String billerName;
    private String billerCategory;
    private String billerCode;
    private String billerLogo;
    private BigDecimal convenienceFee;
    private String consumerNumberLabel;
    private String consumerNumberRegex;
    private Boolean isActive;
    private Boolean supportsFetchBill;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
}