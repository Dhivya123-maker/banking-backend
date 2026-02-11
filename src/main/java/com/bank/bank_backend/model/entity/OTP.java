package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "OTP_VERIFICATION")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OTP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OTP_ID")
    private Long otpId;

    @Column(name = "MOBILE_NUMBER", length = 10)
    private String mobileNumber;

    @Column(name = "EMAIL", length = 100)
    private String email;

    @Column(name = "OTP_CODE", nullable = false, length = 6)
    private String otpCode;

    @Column(name = "OTP_TYPE", nullable = false, length = 30)
    private String otpType;

    @Column(name = "IS_VERIFIED", length = 1)
    private String isVerified = "N";

    @Column(name = "ATTEMPTS")
    private Integer attempts = 0;

    @Column(name = "MAX_ATTEMPTS")
    private Integer maxAttempts = 3;

    @Column(name = "GENERATED_AT")
    private LocalDateTime generatedAt;

    @Column(name = "EXPIRES_AT", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "VERIFIED_AT")
    private LocalDateTime verifiedAt;

    @Column(name = "IP_ADDRESS", length = 50)
    private String ipAddress;

    @Column(name = "USER_AGENT", length = 500)
    private String userAgent;

    @Column(name = "DEVICE_ID", length = 100)
    private String deviceId;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}