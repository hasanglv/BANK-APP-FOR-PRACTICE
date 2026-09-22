package com.banking.bank_app.scheduler;

import com.banking.bank_app.repository.AccountRepository;
import com.banking.bank_app.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class InterestCalculationJob {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    // İllik faiz dərəcəsi 3% fərz edək
    private static final BigDecimal ANNUAL_RATE = new BigDecimal("0.03");
    private static final int BATCH_SIZE = 500;
}

