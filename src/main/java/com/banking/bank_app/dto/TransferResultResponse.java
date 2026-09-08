package com.banking.bank_app.dto;

import java.math.BigDecimal;

public record TransferResultResponse(
        String fromUsername,
        String toUsername,
        BigDecimal amount,
        BigDecimal fromNewBalance
) {}