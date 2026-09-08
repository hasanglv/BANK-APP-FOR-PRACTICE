package com.banking.bank_app.exception;

import org.springframework.http.HttpStatus;

public class RefreshTokenExpiredException extends BankingException{
    protected RefreshTokenExpiredException(String message, HttpStatus status) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
