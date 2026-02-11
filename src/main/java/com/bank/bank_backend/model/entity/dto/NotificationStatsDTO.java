package com.bank.bank_backend.model.entity.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationStatsDTO {
    private Long totalNotifications;
    private Long unreadCount;
    private Long readCount;
}