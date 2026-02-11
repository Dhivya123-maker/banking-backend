package com.bank.bank_backend.model.entity.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String fullName;
    private String email;
    private String address;
    private String city;
    private String state;
    private String pincode;
}
