package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    // Find all beneficiaries for a user
    List<Beneficiary> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Find favorite beneficiaries
    @Query("SELECT b FROM Beneficiary b WHERE b.userId = :userId AND b.isFavorite = 1 ORDER BY b.beneficiaryName ASC")
    List<Beneficiary> findFavoritesByUserId(@Param("userId") Long userId);

    // Find by account number
    Optional<Beneficiary> findByUserIdAndAccountNumber(Long userId, String accountNumber);

    // Check if beneficiary exists
    boolean existsByUserIdAndAccountNumber(Long userId, String accountNumber);

    // Search beneficiaries by name
    @Query("SELECT b FROM Beneficiary b WHERE b.userId = :userId AND LOWER(b.beneficiaryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY b.beneficiaryName ASC")
    List<Beneficiary> searchByName(@Param("userId") Long userId, @Param("searchTerm") String searchTerm);

    // Find by type
    List<Beneficiary> findByUserIdAndBeneficiaryType(Long userId, String beneficiaryType);

    // Find frequently used beneficiaries
    @Query("SELECT b FROM Beneficiary b WHERE b.userId = :userId ORDER BY b.totalTransactions DESC, b.totalAmount DESC")
    List<Beneficiary> findFrequentlyUsed(@Param("userId") Long userId);
}