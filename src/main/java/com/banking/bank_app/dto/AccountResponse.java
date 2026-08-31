package com.banking.bank_app.dto;

import java.math.BigDecimal;

public record AccountResponse(Long id, BigDecimal balance, String username) {}
