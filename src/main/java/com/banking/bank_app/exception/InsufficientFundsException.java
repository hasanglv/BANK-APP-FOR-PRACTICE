package com.banking.bank_app.exception;

import org.springframework.http.HttpStatus;

public class InsufficientFundsException extends BankingException {
    public InsufficientFundsException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_CONTENT);
    }
}
