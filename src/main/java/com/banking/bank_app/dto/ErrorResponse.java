package com.banking.bank_app.dto;

import java.time.LocalDateTime;

import java.time.LocalDateTime;

public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        String path
) {}