package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Find all notifications for a user (not deleted)
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.isDeleted = 0 ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    // Find unread notifications
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.isRead = 0 AND n.isDeleted = 0 ORDER BY n.createdAt DESC")
    List<Notification> findUnreadByUserId(@Param("userId") Long userId);

    // Find by type
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.notificationType = :type AND n.isDeleted = 0 ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);

    // Count unread notifications
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.userId = :userId AND n.isRead = 0 AND n.isDeleted = 0")
    Long countUnreadByUserId(@Param("userId") Long userId);

    // Mark as read
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = 1, n.readAt = CURRENT_TIMESTAMP WHERE n.notificationId = :notificationId AND n.userId = :userId")
    int markAsRead(@Param("notificationId") Long notificationId, @Param("userId") Long userId);

    // Mark all as read
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = 1, n.readAt = CURRENT_TIMESTAMP WHERE n.userId = :userId AND n.isRead = 0")
    int markAllAsRead(@Param("userId") Long userId);

    // Soft delete notification
    @Modifying
    @Query("UPDATE Notification n SET n.isDeleted = 1 WHERE n.notificationId = :notificationId AND n.userId = :userId")
    int softDelete(@Param("notificationId") Long notificationId, @Param("userId") Long userId);

    // Delete all notifications for user
    @Modifying
    @Query("UPDATE Notification n SET n.isDeleted = 1 WHERE n.userId = :userId")
    int deleteAllForUser(@Param("userId") Long userId);
}