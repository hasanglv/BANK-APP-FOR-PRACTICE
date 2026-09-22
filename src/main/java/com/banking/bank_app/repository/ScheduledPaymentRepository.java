package com.banking.bank_app.repository;

import com.banking.bank_app.entity.ScheduledPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduledPaymentRepository extends JpaRepository<ScheduledPayment,Long> {

    @Query("""
            SELECT sp FROM ScheduledPayment sp
            JOIN FETCH sp.fromAccount fa
            JOIN FETCH sp.toAccount ta
            WHERE sp.active = true AND sp.nextRunAt <= :now
            """
    )
    List<ScheduledPayment> findDuePayments(@Param("now")LocalDateTime now);
}
