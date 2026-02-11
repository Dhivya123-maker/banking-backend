package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileDTO {
    private Long userId;
    private String customerId;
    private String fullName;
    private String mobileNumber;
    private String email;
    private String dateOfBirth;
    private String gender;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String kycStatus;
    private String accountStatus;
    private String profileImagePath;
}
