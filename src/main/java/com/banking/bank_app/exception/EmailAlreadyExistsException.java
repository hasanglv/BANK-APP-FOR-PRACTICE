package com.banking.bank_app.exception;

import org.springframework.http.HttpStatus;

public class EmailAlreadyExistsException extends BankingException{
    protected EmailAlreadyExistsException(String message, HttpStatus status) {
        super(message, HttpStatus.CONFLICT);
    }
}
