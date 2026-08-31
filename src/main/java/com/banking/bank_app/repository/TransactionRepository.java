package com.banking.bank_app.repository;

import com.banking.bank_app.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Bu JPQL sorğusu daxildə SQL INNER JOIN-ə çevrilir:
    @Query("SELECT t FROM Transaction t JOIN t.account a WHERE a.user.username = :username ORDER BY t.createdAt DESC")
    List<Transaction> findAllByUsername(@Param("username") String username);
}