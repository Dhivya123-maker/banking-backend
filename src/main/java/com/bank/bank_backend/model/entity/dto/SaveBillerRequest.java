package com.bank.bank_backend.model.entity.dto;

import lombok.Data;

@Data
public class SaveBillerRequest {
    private Long billerId;
    private String consumerNumber;
    private String nickname;
}