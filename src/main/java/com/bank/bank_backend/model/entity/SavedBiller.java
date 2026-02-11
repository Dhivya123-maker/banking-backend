package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "SAVED_BILLERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SavedBiller {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "saved_biller_seq")
    @SequenceGenerator(name = "saved_biller_seq", sequenceName = "SAVED_BILLERS_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long savedBillerId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "BILLER_ID", nullable = false)
    private Long billerId;

    @Column(name = "NICKNAME", length = 100)
    private String nickname;

    @Column(name = "CONSUMER_NUMBER", nullable = false, length = 100)
    private String consumerNumber;

    @Column(name = "IS_AUTOPAY_ENABLED")
    private Integer isAutopayEnabled;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (isAutopayEnabled == null) {
            isAutopayEnabled = 0;
        }
    }
}