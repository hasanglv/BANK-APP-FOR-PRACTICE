package com.banking.bank_app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "scheduled_payments")
@Getter
@Setter
public class ScheduledPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    @Column(nullable = false)
    private BigDecimal amount;

    // Növbəti işə düşmə vaxtı — planlayıcı bunu yoxlayacaq
    @Column(nullable = false)
    private LocalDateTime nextRunAt;

    // Nə qədər tez-tez təkrarlanır (sadəlik üçün gün sayı ilə)
    @Column(nullable = false)
    private Integer intervalDays;

    @Column(nullable = false)
    private Boolean active = true;

    private LocalDateTime lastRunAt;

}
