package com.banking.bank_app.service;

import com.banking.bank_app.dto.AccountResponse;
import com.banking.bank_app.dto.IncrementRequest;
import com.banking.bank_app.dto.TransactionResultResponse;
import com.banking.bank_app.dto.WithdrawRequest;

public interface AccountService {
    AccountResponse getMyAccount(String username);
    TransactionResultResponse increment(String username, IncrementRequest request);
    TransactionResultResponse withdraw(String username, WithdrawRequest request);
}