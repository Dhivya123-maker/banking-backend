package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.QRPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QRPaymentRepository extends JpaRepository<QRPayment, Long> {

    // Find by QR code
    Optional<QRPayment> findByQrCode(String qrCode);

    // Find all QR payments for user
    List<QRPayment> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Find by type
    @Query("SELECT q FROM QRPayment q WHERE q.userId = :userId AND q.qrType = :type ORDER BY q.createdAt DESC")
    List<QRPayment> findByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);

    // Find active (not expired) QR codes
    @Query("SELECT q FROM QRPayment q WHERE q.userId = :userId AND q.isExpired = 0 AND q.paymentStatus = 'PENDING' ORDER BY q.createdAt DESC")
    List<QRPayment> findActiveQRCodes(@Param("userId") Long userId);

    // Check if QR code exists
    boolean existsByQrCode(String qrCode);
}