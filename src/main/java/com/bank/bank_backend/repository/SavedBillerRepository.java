package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.SavedBiller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedBillerRepository extends JpaRepository<SavedBiller, Long> {

    // Find all saved billers for a user
    List<SavedBiller> findByUserId(Long userId);

    // Find saved biller by user, biller, and consumer number
    Optional<SavedBiller> findByUserIdAndBillerIdAndConsumerNumber(
            Long userId,
            Long billerId,
            String consumerNumber
    );

    // Check if biller is already saved
    boolean existsByUserIdAndBillerIdAndConsumerNumber(
            Long userId,
            Long billerId,
            String consumerNumber
    );
}