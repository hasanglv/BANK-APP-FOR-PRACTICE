package com.banking.bank_app.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter @Setter
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fromUsername;
    private String toUsername;
    private BigDecimal amount;
    private String status;       // "ATTEMPTED", "SUCCESS", "FAILED"
    private String failureReason; // null ola bilər

    private LocalDateTime createdAt;
}