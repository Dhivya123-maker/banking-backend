package com.bank.bank_backend.model.entity.dto;

import lombok.Data;

@Data
public class CreateNotificationRequest {
    private Long userId;
    private String notificationType;
    private String title;
    private String message;
    private Long referenceId;
    private String referenceType;
    private String priority; // LOW, NORMAL, HIGH, URGENT
    private String actionUrl;
    private String icon;
}