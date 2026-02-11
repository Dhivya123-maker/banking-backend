package com.bank.bank_backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "NOTIFICATIONS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_seq")
    @SequenceGenerator(name = "notification_seq", sequenceName = "NOTIFICATIONS_SEQ", allocationSize = 1)
    @Column(name = "NOTIFICATION_ID")
    private Long notificationId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "NOTIFICATION_TYPE", nullable = false, length = 50)
    private String notificationType;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "MESSAGE", nullable = false, length = 1000)
    private String message;

    @Column(name = "REFERENCE_ID")
    private Long referenceId;

    @Column(name = "REFERENCE_TYPE", length = 50)
    private String referenceType;

    @Column(name = "IS_READ")
    private Integer isRead;

    @Column(name = "IS_DELETED")
    private Integer isDeleted;

    @Column(name = "PRIORITY", length = 20)
    private String priority;

    @Column(name = "ACTION_URL", length = 500)
    private String actionUrl;

    @Column(name = "ICON", length = 50)
    private String icon;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "READ_AT")
    private LocalDateTime readAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) {
            isRead = 0;
        }
        if (isDeleted == null) {
            isDeleted = 0;
        }
        if (priority == null) {
            priority = "NORMAL";
        }
    }
}
