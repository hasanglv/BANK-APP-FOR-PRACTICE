package com.banking.bank_app.exception;

import org.springframework.http.HttpStatus;

public class AccountNotFound extends BankingException {
    public AccountNotFound(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}

