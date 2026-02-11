package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.Biller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillerRepository extends JpaRepository<Biller, Long> {

    // Find all active billers
    @Query("SELECT b FROM Biller b WHERE b.isActive = 1 ORDER BY b.billerName ASC")
    List<Biller> findAllActive();

    // Find billers by category
    @Query("SELECT b FROM Biller b WHERE b.billerCategory = :category AND b.isActive = 1 ORDER BY b.billerName ASC")
    List<Biller> findByCategory(@Param("category") String category);

    // Find biller by code
    Optional<Biller> findByBillerCode(String billerCode);

    // Search billers by name
    @Query("SELECT b FROM Biller b WHERE LOWER(b.billerName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND b.isActive = 1")
    List<Biller> searchByName(@Param("searchTerm") String searchTerm);
}