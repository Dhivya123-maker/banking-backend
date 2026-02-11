package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "USER_SESSIONS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSession {

    @Id
    @Column(name = "SESSION_ID", length = 100)
    private String sessionId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "JWT_TOKEN", nullable = false)
    @Lob
    private String jwtToken;

    @Column(name = "REFRESH_TOKEN", length = 256)
    private String refreshToken;

    @Column(name = "DEVICE_ID", length = 100)
    private String deviceId;

    @Column(name = "DEVICE_TYPE", length = 50)
    private String deviceType;

    @Column(name = "OS_TYPE", length = 50)
    private String osType;

    @Column(name = "APP_VERSION", length = 20)
    private String appVersion;

    @Column(name = "IP_ADDRESS", length = 50)
    private String ipAddress;

    @Column(name = "USER_AGENT", length = 500)
    private String userAgent;

    @Column(name = "IS_ACTIVE", length = 1)
    private String isActive = "Y";

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "EXPIRES_AT", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "LAST_ACTIVITY")
    private LocalDateTime lastActivity;

    @Column(name = "LOGOUT_AT")
    private LocalDateTime logoutAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastActivity = LocalDateTime.now();
    }
}
