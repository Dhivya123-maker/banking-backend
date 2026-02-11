package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "BILLERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Biller {

    @Id
    @Column(name = "ID")
    private Long billerId;

    @Column(name = "BILLER_NAME", nullable = false, length = 200)
    private String billerName;

    @Column(name = "BILLER_CODE", nullable = false, unique = true, length = 50)
    private String billerCode;

    @Column(name = "CATEGORY", nullable = false, length = 50)
    private String billerCategory;

    @Column(name = "ICON_URL", length = 500)
    private String billerLogo;

    @Column(name = "CONVENIENCE_FEE", precision = 15, scale = 2)
    private BigDecimal convenienceFee;

    @Column(name = "CONSUMER_NUMBER_LABEL", length = 100)
    private String consumerNumberLabel;

    @Column(name = "CONSUMER_NUMBER_REGEX", length = 200)
    private String consumerNumberRegex;

    @Column(name = "MIN_AMOUNT", precision = 15, scale = 2)
    private BigDecimal minAmount;

    @Column(name = "MAX_AMOUNT", precision = 15, scale = 2)
    private BigDecimal maxAmount;

    @Column(name = "IS_ACTIVE")
    private Integer isActive;

    @Column(name = "SUPPORTS_FETCH_BILL")
    private Integer supportsFetchBill;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) {
            isActive = 1;
        }
        if (supportsFetchBill == null) {
            supportsFetchBill = 0;
        }
    }
}