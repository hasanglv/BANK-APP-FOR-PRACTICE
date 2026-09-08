package com.banking.bank_app.dto;

import java.math.BigDecimal;

public record TransactionResultResponse(
        String username,
        BigDecimal amount,
        BigDecimal newBalance
) {}