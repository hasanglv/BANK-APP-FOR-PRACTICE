package com.banking.bank_app.dto;

import com.banking.bank_app.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionFilter(
        TransactionType transactionType,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        LocalDateTime from,
        LocalDateTime to
) {
}
