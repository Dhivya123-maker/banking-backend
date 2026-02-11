package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.MoneyRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MoneyRequestRepository extends JpaRepository<MoneyRequest, Long> {

    // Find all requests sent by user (outgoing)
    @Query("SELECT mr FROM MoneyRequest mr WHERE mr.requesterId = :userId ORDER BY mr.createdAt DESC")
    List<MoneyRequest> findByRequesterId(@Param("userId") Long userId);

    // Find all requests received by user (incoming)
    @Query("SELECT mr FROM MoneyRequest mr WHERE mr.requesteeId = :userId ORDER BY mr.createdAt DESC")
    List<MoneyRequest> findByRequesteeId(@Param("userId") Long userId);

    // Find all pending requests received by user
    @Query("SELECT mr FROM MoneyRequest mr WHERE mr.requesteeId = :userId AND mr.status = 'PENDING' ORDER BY mr.createdAt DESC")
    List<MoneyRequest> findPendingRequestsByRequesteeId(@Param("userId") Long userId);

    // Find all requests involving user (sent or received)
    @Query("SELECT mr FROM MoneyRequest mr WHERE mr.requesterId = :userId OR mr.requesteeId = :userId ORDER BY mr.createdAt DESC")
    List<MoneyRequest> findAllByUserId(@Param("userId") Long userId);
}