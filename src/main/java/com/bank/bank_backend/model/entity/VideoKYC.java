package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "VIDEO_KYC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VideoKYC {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "VIDEO_KYC_ID")
    private Long videoKycId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "SESSION_ID", unique = true, nullable = false, length = 100)
    private String sessionId;

    @Column(name = "VIDEO_URL", length = 500)
    private String videoUrl;

    @Column(name = "VIDEO_PATH", length = 500)
    private String videoPath;

    @Column(name = "VIDEO_DURATION", precision = 10, scale = 2)
    private BigDecimal videoDuration;

    @Column(name = "FACE_SNAPSHOTS")
    @Lob
    private String faceSnapshots;

    @Column(name = "LIVENESS_SCORE", precision = 5, scale = 2)
    private BigDecimal livenessScore;

    @Column(name = "FACE_MATCH_SCORE", precision = 5, scale = 2)
    private BigDecimal faceMatchScore;

    @Column(name = "OVERALL_SCORE", precision = 5, scale = 2)
    private BigDecimal overallScore;

    @Column(name = "AGENT_ID", length = 50)
    private String agentId;

    @Column(name = "AGENT_NAME", length = 100)
    private String agentName;

    @Column(name = "AGENT_REMARKS")
    @Lob
    private String agentRemarks;

    @Column(name = "VERIFICATION_STATUS", length = 20)
    private String verificationStatus = "PENDING";

    @Column(name = "SCHEDULED_TIME")
    private LocalDateTime scheduledTime;

    @Column(name = "STARTED_AT")
    private LocalDateTime startedAt;

    @Column(name = "COMPLETED_AT")
    private LocalDateTime completedAt;

    @Column(name = "APPROVED_AT")
    private LocalDateTime approvedAt;

    @Column(name = "IP_ADDRESS", length = 50)
    private String ipAddress;

    @Column(name = "DEVICE_INFO", length = 500)
    private String deviceInfo;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}