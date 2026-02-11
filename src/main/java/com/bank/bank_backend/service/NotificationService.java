package com.bank.bank_backend.service;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.Notification;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Get all notifications for user
     */
    public ApiResponse<List<NotificationDTO>> getAllNotifications(Long userId) {
        log.info("Getting all notifications for user: {}", userId);

        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<NotificationDTO> notificationDTOs = notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(notificationDTOs, "Notifications retrieved successfully");
    }

    /**
     * Get unread notifications
     */
    public ApiResponse<List<NotificationDTO>> getUnreadNotifications(Long userId) {
        log.info("Getting unread notifications for user: {}", userId);

        List<Notification> notifications = notificationRepository.findUnreadByUserId(userId);

        List<NotificationDTO> notificationDTOs = notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(notificationDTOs, "Unread notifications retrieved successfully");
    }

    /**
     * Get notifications by type
     */
    public ApiResponse<List<NotificationDTO>> getNotificationsByType(Long userId, String type) {
        log.info("Getting notifications by type {} for user: {}", type, userId);

        List<Notification> notifications = notificationRepository.findByUserIdAndType(userId, type);

        List<NotificationDTO> notificationDTOs = notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(notificationDTOs, "Notifications retrieved successfully");
    }

    /**
     * Get notification statistics
     */
    public ApiResponse<NotificationStatsDTO> getNotificationStats(Long userId) {
        log.info("Getting notification stats for user: {}", userId);

        List<Notification> allNotifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        Long unreadCount = notificationRepository.countUnreadByUserId(userId);

        NotificationStatsDTO stats = NotificationStatsDTO.builder()
                .totalNotifications((long) allNotifications.size())
                .unreadCount(unreadCount)
                .readCount(allNotifications.size() - unreadCount)
                .build();

        return ApiResponse.success(stats, "Notification stats retrieved successfully");
    }

    /**
     * Get notification by ID
     */
    public ApiResponse<NotificationDTO> getNotificationById(Long userId, Long notificationId) {
        log.info("Getting notification {} for user: {}", notificationId, userId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BusinessException("Notification not found"));

        // Verify ownership
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        NotificationDTO dto = convertToDTO(notification);

        return ApiResponse.success(dto, "Notification retrieved successfully");
    }

    /**
     * Create notification (internal use)
     */
    @Transactional
    public ApiResponse<NotificationDTO> createNotification(CreateNotificationRequest request) {
        log.info("Creating notification for user: {}", request.getUserId());

        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setNotificationType(request.getNotificationType());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setReferenceId(request.getReferenceId());
        notification.setReferenceType(request.getReferenceType());
        notification.setPriority(request.getPriority() != null ? request.getPriority() : "NORMAL");
        notification.setActionUrl(request.getActionUrl());
        notification.setIcon(request.getIcon());

        notification = notificationRepository.save(notification);

        log.info("Notification created successfully: {}", notification.getNotificationId());

        NotificationDTO dto = convertToDTO(notification);

        return ApiResponse.success(dto, "Notification created successfully");
    }

    /**
     * Mark notification as read
     */
    @Transactional
    public ApiResponse<NotificationDTO> markAsRead(Long userId, Long notificationId) {
        log.info("Marking notification {} as read for user: {}", notificationId, userId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BusinessException("Notification not found"));

        // Verify ownership
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        // Already read
        if (notification.getIsRead() == 1) {
            return ApiResponse.success(convertToDTO(notification), "Notification already marked as read");
        }

        notification.setIsRead(1);
        notification.setReadAt(LocalDateTime.now());
        notification = notificationRepository.save(notification);

        log.info("Notification marked as read successfully");

        NotificationDTO dto = convertToDTO(notification);

        return ApiResponse.success(dto, "Notification marked as read");
    }

    /**
     * Mark all notifications as read
     */
    @Transactional
    public ApiResponse<String> markAllAsRead(Long userId) {
        log.info("Marking all notifications as read for user: {}", userId);

        int updatedCount = notificationRepository.markAllAsRead(userId);

        log.info("Marked {} notifications as read", updatedCount);

        return ApiResponse.success(null, updatedCount + " notifications marked as read");
    }

    /**
     * Delete notification
     */
    @Transactional
    public ApiResponse<String> deleteNotification(Long userId, Long notificationId) {
        log.info("Deleting notification {} for user: {}", notificationId, userId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BusinessException("Notification not found"));

        // Verify ownership
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        // Soft delete
        notification.setIsDeleted(1);
        notificationRepository.save(notification);

        log.info("Notification deleted successfully");

        return ApiResponse.success(null, "Notification deleted successfully");
    }

    /**
     * Delete all notifications for user
     */
    @Transactional
    public ApiResponse<String> deleteAllNotifications(Long userId) {
        log.info("Deleting all notifications for user: {}", userId);

        int deletedCount = notificationRepository.deleteAllForUser(userId);

        log.info("Deleted {} notifications", deletedCount);

        return ApiResponse.success(null, deletedCount + " notifications deleted");
    }

    /**
     * Helper: Create transaction notification
     */
    @Transactional
    public void createTransactionNotification(Long userId, String title, String message, Long transactionId) {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserId(userId);
        request.setNotificationType("TRANSACTION");
        request.setTitle(title);
        request.setMessage(message);
        request.setReferenceId(transactionId);
        request.setReferenceType("TRANSACTION");
        request.setPriority("NORMAL");
        request.setIcon("swap_horiz");
        request.setActionUrl("/transactions");

        createNotification(request);
    }

    /**
     * Helper: Create bill payment notification
     */
    @Transactional
    public void createBillPaymentNotification(Long userId, String billerName, Double amount, Long paymentId) {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserId(userId);
        request.setNotificationType("BILL_PAYMENT");
        request.setTitle("Bill Payment Successful");
        request.setMessage(String.format("Your %s bill payment of ₹%.2f was successful", billerName, amount));
        request.setReferenceId(paymentId);
        request.setReferenceType("BILL_PAYMENT");
        request.setPriority("NORMAL");
        request.setIcon("receipt_long");
        request.setActionUrl("/bill-payments");

        createNotification(request);
    }

    /**
     * Helper: Create security notification
     */
    @Transactional
    public void createSecurityNotification(Long userId, String title, String message) {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserId(userId);
        request.setNotificationType("SECURITY");
        request.setTitle(title);
        request.setMessage(message);
        request.setPriority("HIGH");
        request.setIcon("security");

        createNotification(request);
    }

    /**
     * Convert Notification to DTO
     */
    private NotificationDTO convertToDTO(Notification notification) {
        return NotificationDTO.builder()
                .notificationId(notification.getNotificationId())
                .notificationType(notification.getNotificationType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .referenceId(notification.getReferenceId())
                .referenceType(notification.getReferenceType())
                .isRead(notification.getIsRead() == 1)
                .priority(notification.getPriority())
                .actionUrl(notification.getActionUrl())
                .icon(notification.getIcon())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .build();
    }
}