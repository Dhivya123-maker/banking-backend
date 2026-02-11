package com.bank.bank_backend.controller;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class NotificationController {

    private final NotificationService notificationService;
    private final JwtTokenProvider jwtTokenProvider;

    private Long extractUserId(String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Long userId = jwtTokenProvider.getUserIdFromToken(token);

            if (userId == null) {
                throw new BusinessException("Invalid authentication token");
            }

            return userId;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            throw new BusinessException("Session expired. Please login again.");
        } catch (Exception e) {
            throw new BusinessException("Invalid authentication token");
        }
    }

    /**
     * Get all notifications
     */
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getAllNotifications(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get all notifications for user: {}", userId);

        return ResponseEntity.ok(notificationService.getAllNotifications(userId));
    }

    /**
     * Get unread notifications
     */
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getUnreadNotifications(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get unread notifications for user: {}", userId);

        return ResponseEntity.ok(notificationService.getUnreadNotifications(userId));
    }

    /**
     * Get notifications by type
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getNotificationsByType(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String type) {

        Long userId = extractUserId(authHeader);
        log.info("Get notifications by type {} for user: {}", type, userId);

        return ResponseEntity.ok(notificationService.getNotificationsByType(userId, type));
    }

    /**
     * Get notification statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<NotificationStatsDTO>> getNotificationStats(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get notification stats for user: {}", userId);

        return ResponseEntity.ok(notificationService.getNotificationStats(userId));
    }

    /**
     * Get notification by ID
     */
    @GetMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<NotificationDTO>> getNotificationById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long notificationId) {

        Long userId = extractUserId(authHeader);
        log.info("Get notification {} for user: {}", notificationId, userId);

        return ResponseEntity.ok(notificationService.getNotificationById(userId, notificationId));
    }

    /**
     * Mark notification as read
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationDTO>> markAsRead(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long notificationId) {

        Long userId = extractUserId(authHeader);
        log.info("Mark notification {} as read for user: {}", notificationId, userId);

        return ResponseEntity.ok(notificationService.markAsRead(userId, notificationId));
    }

    /**
     * Mark all notifications as read
     */
    @PutMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Mark all notifications as read for user: {}", userId);

        return ResponseEntity.ok(notificationService.markAllAsRead(userId));
    }

    /**
     * Delete notification
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<String>> deleteNotification(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long notificationId) {

        Long userId = extractUserId(authHeader);
        log.info("Delete notification {} for user: {}", notificationId, userId);

        return ResponseEntity.ok(notificationService.deleteNotification(userId, notificationId));
    }

    /**
     * Delete all notifications
     */
    @DeleteMapping("/clear-all")
    public ResponseEntity<ApiResponse<String>> deleteAllNotifications(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Delete all notifications for user: {}", userId);

        return ResponseEntity.ok(notificationService.deleteAllNotifications(userId));
    }

    /**
     * Create notification (for testing purposes)
     */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<NotificationDTO>> createNotification(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody CreateNotificationRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Create notification for user: {}", userId);

        // Set userId from token
        request.setUserId(userId);

        return ResponseEntity.ok(notificationService.createNotification(request));
    }
}