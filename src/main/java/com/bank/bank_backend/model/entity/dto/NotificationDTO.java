package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class NotificationDTO {
    private Long notificationId;
    private String notificationType;
    private String title;
    private String message;
    private Long referenceId;
    private String referenceType;
    private Boolean isRead;
    private String priority;
    private String actionUrl;
    private String icon;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
}
