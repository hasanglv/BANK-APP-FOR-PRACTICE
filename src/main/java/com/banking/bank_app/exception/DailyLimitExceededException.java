package com.banking.bank_app.exception;

import org.springframework.http.HttpStatus;

public class DailyLimitExceededException extends BankingException{
    public DailyLimitExceededException(String message, HttpStatus status) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
