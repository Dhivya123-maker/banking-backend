package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.CardTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {

    // Find transactions by card
    @Query("SELECT ct FROM CardTransaction ct WHERE ct.cardId = :cardId ORDER BY ct.createdAt DESC")
    List<CardTransaction> findByCardId(@Param("cardId") Long cardId);

    // Find recent transactions (last 10)
    @Query("SELECT ct FROM CardTransaction ct WHERE ct.cardId = :cardId ORDER BY ct.createdAt DESC")
    List<CardTransaction> findRecentByCardId(@Param("cardId") Long cardId);

    // Find transactions by date range
    @Query("SELECT ct FROM CardTransaction ct WHERE ct.cardId = :cardId AND ct.createdAt BETWEEN :startDate AND :endDate ORDER BY ct.createdAt DESC")
    List<CardTransaction> findByCardIdAndDateRange(
            @Param("cardId") Long cardId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Find transactions by status
    @Query("SELECT ct FROM CardTransaction ct WHERE ct.cardId = :cardId AND ct.transactionStatus = :status ORDER BY ct.createdAt DESC")
    List<CardTransaction> findByCardIdAndStatus(
            @Param("cardId") Long cardId,
            @Param("status") String status
    );
}