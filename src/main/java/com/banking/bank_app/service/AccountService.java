package com.banking.bank_app.service;

import com.banking.bank_app.dto.AccountResponse;
import com.banking.bank_app.dto.IncrementRequest;

public interface AccountService {
    AccountResponse getMyAccount(String username);
    AccountResponse increment(String username, IncrementRequest request);
}