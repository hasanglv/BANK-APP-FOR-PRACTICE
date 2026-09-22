package com.banking.bank_app.repository;

import com.banking.bank_app.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    // Bu JPQL sorğusu daxildə SQL INNER JOIN-ə çevrilir:
    @Query("SELECT t FROM Transaction t JOIN t.account a WHERE a.user.username = :username ORDER BY t.createdAt DESC")
    List<Transaction> findAllByUsername(@Param("username") String username);

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.account a
            JOIN FETCH a.user u
            WHERE u.username = :username
            """)
    Page<Transaction> findPageByUsername(@Param("username") String username, Pageable pageable);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.account.user.username = :username
        AND t.type = 'TRANSFER_OUT'
        AND t.createdAt >= :since
        """)
    BigDecimal sumTransferOutSince(@Param("username") String username, @Param("since")LocalDateTime since);
}
