package com.bank.bank_backend.model.entity.dto;

import lombok.Data;

@Data
public class ChangeMpinRequest {
    private String currentMpin;
    private String newMpin;
}