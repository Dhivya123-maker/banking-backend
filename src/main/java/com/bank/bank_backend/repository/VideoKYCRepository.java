package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.VideoKYC;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VideoKYCRepository extends JpaRepository<VideoKYC, Long> {

    Optional<VideoKYC> findBySessionId(String sessionId);

    List<VideoKYC> findByUserId(Long userId);

    Optional<VideoKYC> findByUserIdAndVerificationStatus(Long userId, String verificationStatus);

    boolean existsByUserIdAndVerificationStatusIn(Long userId, List<String> statuses);
}