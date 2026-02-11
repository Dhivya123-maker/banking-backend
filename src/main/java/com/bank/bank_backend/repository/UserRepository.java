package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Use native query to force exact SQL
    @Query(value = "SELECT * FROM USERS WHERE MOBILE_NUMBER = :mobileNumber", nativeQuery = true)
    Optional<User> findByMobileNumber(@Param("mobileNumber") String mobileNumber);

    @Query(value = "SELECT COUNT(*) FROM USERS WHERE MOBILE_NUMBER = :mobileNumber", nativeQuery = true)
    long countByMobileNumber(@Param("mobileNumber") String mobileNumber);

    @Query(value = "SELECT COUNT(*) FROM USERS WHERE EMAIL = :email", nativeQuery = true)
    long countByEmail(@Param("email") String email);

    // Update these to use native queries
    default boolean existsByMobileNumber(String mobileNumber) {
        return countByMobileNumber(mobileNumber) > 0;
    }

    default boolean existsByEmail(String email) {
        return countByEmail(email) > 0;
    }
}