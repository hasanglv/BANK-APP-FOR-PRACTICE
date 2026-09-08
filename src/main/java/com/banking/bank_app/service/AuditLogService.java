package com.banking.bank_app.service;

import java.math.BigDecimal;

public interface AuditLogService {
    void logAttempt(String fromUsername, String toUsername, BigDecimal amount);

    void logResult(String fromUsername, String toUsername, BigDecimal amount, boolean success, String failureReason);
}