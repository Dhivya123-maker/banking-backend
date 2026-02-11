package com.bank.bank_backend.repository;


import com.bank.bank_backend.model.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<UserSession, String> {

    Optional<UserSession> findBySessionIdAndIsActive(String sessionId, String isActive);

    List<UserSession> findByUserIdAndIsActive(Long userId, String isActive);

    @Modifying
    @Transactional
    @Query("UPDATE UserSession s SET s.isActive = 'N', s.logoutAt = :now WHERE s.userId = :userId AND s.isActive = 'Y'")
    void invalidateAllUserSessions(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Modifying
    @Transactional
    @Query("DELETE FROM UserSession s WHERE s.expiresAt < :date AND s.isActive = 'N'")
    void deleteExpiredSessions(@Param("date") LocalDateTime date);
}