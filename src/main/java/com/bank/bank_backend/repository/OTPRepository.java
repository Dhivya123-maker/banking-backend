package com.bank.bank_backend.repository;


import com.bank.bank_backend.model.entity.OTP;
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
public interface OTPRepository extends JpaRepository<OTP, Long> {

    @Query("SELECT o FROM OTP o WHERE " +
            "(o.mobileNumber = :mobile OR o.email = :email) " +
            "AND o.otpType = :type " +
            "AND o.isVerified = 'N' " +
            "AND o.expiresAt > :now " +
            "ORDER BY o.generatedAt DESC")
    Optional<OTP> findValidOTP(
            @Param("mobile") String mobileNumber,
            @Param("email") String email,
            @Param("type") String otpType,
            @Param("now") LocalDateTime now
    );

    @Modifying
    @Transactional
    @Query("UPDATE OTP o SET o.isVerified = 'N' WHERE " +
            "(o.mobileNumber = :mobile OR o.email = :email) " +
            "AND o.otpType = :type " +
            "AND o.isVerified = 'N'")
    void invalidatePreviousOTPs(
            @Param("mobile") String mobileNumber,
            @Param("email") String email,
            @Param("type") String otpType
    );

    @Modifying
    @Transactional
    @Query("DELETE FROM OTP o WHERE o.expiresAt < :date")
    void deleteExpiredOTPs(@Param("date") LocalDateTime date);

    List<OTP> findByMobileNumberAndOtpTypeOrderByGeneratedAtDesc(String mobileNumber, String otpType);

}