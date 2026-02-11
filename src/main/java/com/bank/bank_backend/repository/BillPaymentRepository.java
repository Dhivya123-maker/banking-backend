package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.BillPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BillPaymentRepository extends JpaRepository<BillPayment, Long> {

    // Find all payments by user
    @Query("SELECT bp FROM BillPayment bp WHERE bp.userId = :userId")
    List<BillPayment> findByUserId(@Param("userId") Long userId);

    // Find payments by status
    @Query("SELECT bp FROM BillPayment bp WHERE bp.userId = :userId AND bp.paymentStatus = :status")
    List<BillPayment> findByUserIdAndStatus(
            @Param("userId") Long userId,
            @Param("status") String status
    );

    // Find payments by date range
    @Query("SELECT bp FROM BillPayment bp WHERE bp.userId = :userId AND bp.createdAt BETWEEN :startDate AND :endDate")
    List<BillPayment> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Find payments by biller
    @Query("SELECT bp FROM BillPayment bp WHERE bp.userId = :userId AND bp.billerId = :billerId")
    List<BillPayment> findByUserIdAndBillerId(
            @Param("userId") Long userId,
            @Param("billerId") Long billerId
    );

    // Get recent payments (last 10)
    @Query("SELECT bp FROM BillPayment bp WHERE bp.userId = :userId")
    List<BillPayment> findRecentByUserId(@Param("userId") Long userId);
}