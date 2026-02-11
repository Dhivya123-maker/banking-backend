package com.bank.bank_backend.repository;

import com.bank.bank_backend.model.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query(value = "SELECT * FROM TRANSACTIONS WHERE ACCOUNT_ID = :accountId ORDER BY CREATED_AT DESC", nativeQuery = true)
    List<Transaction> findByAccountId(@Param("accountId") Long accountId);

    @Query(value = "SELECT * FROM (SELECT * FROM TRANSACTIONS WHERE ACCOUNT_ID = :accountId ORDER BY CREATED_AT DESC) WHERE ROWNUM <= :limit", nativeQuery = true)
    List<Transaction> findRecentByAccountId(@Param("accountId") Long accountId, @Param("limit") int limit);

}