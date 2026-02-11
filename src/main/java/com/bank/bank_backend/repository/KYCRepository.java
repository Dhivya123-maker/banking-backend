package com.bank.bank_backend.repository;


import com.bank.bank_backend.model.entity.KYCDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface KYCRepository extends JpaRepository<KYCDocument, Long> {

    List<KYCDocument> findByUserId(Long userId);

    Optional<KYCDocument> findByUserIdAndDocumentType(Long userId, String documentType);

    @Query("SELECT COUNT(k) FROM KYCDocument k WHERE k.userId = :userId AND k.verificationStatus = 'VERIFIED'")
    long countVerifiedDocuments(@Param("userId") Long userId);

    @Query("SELECT COUNT(k) FROM KYCDocument k WHERE k.userId = :userId AND k.verificationStatus = 'REJECTED'")
    long countRejectedDocuments(@Param("userId") Long userId);

    boolean existsByUserIdAndDocumentTypeAndVerificationStatusNot(Long userId, String documentType, String status);
}