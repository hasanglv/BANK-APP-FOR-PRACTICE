package com.banking.bank_app.exception;

import org.springframework.http.HttpStatus;

public class AccountNotActiveException extends BankingException {
    protected AccountNotActiveException(String message, HttpStatus status) {
        super(message, HttpStatus.CONFLICT);
    }
}
