package com.bank.bank_backend.model.entity.dto;

import lombok.Data;

@Data
public class UpdateCardSettingsRequest {
    private Boolean atmEnabled;
    private Boolean onlineEnabled;
    private Boolean contactlessEnabled;
    private Boolean internationalEnabled;
}