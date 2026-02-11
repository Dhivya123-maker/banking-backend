package com.bank.bank_backend.model.entity.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn;

    private UserInfo user;
    private AccountInfo account;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserInfo {
        private Long userId;
        private String customerId;
        private String fullName;
        private String email;
        private String mobileNumber;
        private String accountStatus;
        private String kycStatus;
        private Boolean biometricEnabled;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AccountInfo {
        private Long accountId;
        private String accountNumber;
        private String accountType;
        private String balance;
        private String accountStatus;
    }
}