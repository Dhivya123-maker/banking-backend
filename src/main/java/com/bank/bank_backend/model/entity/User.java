package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "USERS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "USER_ID")
    private Long userId;

    @Column(name = "CUSTOMER_ID", unique = true, nullable = false, length = 20)
    private String customerId;

    @Column(name = "MOBILE_NUMBER", unique = true, nullable = false, length = 10)
    private String mobileNumber;

    @Column(name = "EMAIL", unique = true, nullable = false, length = 100)
    private String email;

    @Column(name = "FULL_NAME", nullable = false, length = 100)
    private String fullName;

    @Column(name = "DATE_OF_BIRTH")
    private LocalDate dateOfBirth;

    @Column(name = "GENDER", length = 1)
    private String gender;

    @Column(name = "ADDRESS", length = 500)
    private String address;

    @Column(name = "CITY", length = 50)
    private String city;

    @Column(name = "STATE", length = 50)
    private String state;

    @Column(name = "PINCODE", length = 6)
    private String pincode;

    @Column(name = "MPIN_HASH", nullable = false, length = 256)
    private String mpinHash;

    @Column(name = "MPIN_SALT", nullable = false, length = 256)
    private String mpinSalt;

    @Column(name = "ACCOUNT_STATUS", length = 20)
    private String accountStatus;

    @Column(name = "KYC_STATUS", length = 20)
    private String kycStatus;

    @Column(name = "FAILED_LOGIN_ATTEMPTS")
    private Integer failedLoginAttempts = 0;

    @Column(name = "LAST_LOGIN")
    private LocalDateTime lastLogin;

    @Column(name = "BIOMETRIC_ENABLED", length = 1)
    private String biometricEnabled = "N";

    @Column(name = "BIOMETRIC_PUBLIC_KEY")
    @Lob
    private String biometricPublicKey;

    @Column(name = "PROFILE_IMAGE_PATH", length = 500)
    private String profileImagePath;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @Column(name = "CREATED_BY", length = 50)
    private String createdBy = "SYSTEM";

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}