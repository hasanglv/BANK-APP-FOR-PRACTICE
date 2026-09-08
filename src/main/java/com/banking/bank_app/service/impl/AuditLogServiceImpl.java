package com.banking.bank_app.service.impl;

import com.banking.bank_app.entity.AuditLog;
import com.banking.bank_app.repository.AuditLogRepository;
import com.banking.bank_app.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    // REQUIRES_NEW: bu metod öz tam müstəqil tranzaksiyasında işləyir.
    // TransferService-in əsas tranzaksiyası nə vaxtsa rollback olsa belə,
    // bu log artıq AYRICA commit olunduğu üçün DB-də QALIR.
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAttempt(String fromUsername, String toUsername, BigDecimal amount) {
        AuditLog log = new AuditLog();
        log.setFromUsername(fromUsername);
        log.setToUsername(toUsername);
        log.setAmount(amount);
        log.setStatus("ATTEMPTED");
        log.setCreatedAt(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logResult(String fromUsername, String toUsername, BigDecimal amount, boolean success, String failureReason) {
        AuditLog log = new AuditLog();
        log.setFromUsername(fromUsername);
        log.setToUsername(toUsername);
        log.setAmount(amount);
        log.setStatus(success ? "SUCCESS" : "FAILED");
        log.setFailureReason(failureReason);
        log.setCreatedAt(LocalDateTime.now());
        auditLogRepository.save(log);
    }
}