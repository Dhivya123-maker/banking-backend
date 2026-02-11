package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    // Find all cards by user
    @Query("SELECT c FROM Card c WHERE c.userId = :userId ORDER BY c.isPrimary DESC, c.createdAt DESC")
    List<Card> findByUserId(@Param("userId") Long userId);

    // Find active cards by user
    @Query("SELECT c FROM Card c WHERE c.userId = :userId AND c.cardStatus = 'ACTIVE' ORDER BY c.isPrimary DESC")
    List<Card> findActiveCardsByUserId(@Param("userId") Long userId);

    // Find primary card
    @Query("SELECT c FROM Card c WHERE c.userId = :userId AND c.isPrimary = 1")
    Optional<Card> findPrimaryCard(@Param("userId") Long userId);

    // Find card by card number
    Optional<Card> findByCardNumber(String cardNumber);

    // Check if card exists
    boolean existsByCardNumber(String cardNumber);

    // Count active cards
    @Query("SELECT COUNT(c) FROM Card c WHERE c.userId = :userId AND c.cardStatus = 'ACTIVE'")
    long countActiveCards(@Param("userId") Long userId);
}