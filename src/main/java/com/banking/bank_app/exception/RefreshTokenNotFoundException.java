package com.banking.bank_app.exception;

import org.springframework.http.HttpStatus;

public class RefreshTokenNotFoundException extends BankingException{
    public RefreshTokenNotFoundException(String message, HttpStatus status) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
