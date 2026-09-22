package com.banking.bank_app.service;

import com.banking.bank_app.dto.AccountResponse;
import com.banking.bank_app.dto.IncrementRequest;
import com.banking.bank_app.dto.TransactionResultResponse;
import com.banking.bank_app.dto.WithdrawRequest;
import com.banking.bank_app.entity.enums.AccountStatus;

public interface AccountService {
    AccountResponse getMyAccount(String username);
    TransactionResultResponse increment(String username, IncrementRequest request);
    TransactionResultResponse withdraw(String username, WithdrawRequest request);
    void updateAccountStatus(Long accountId, AccountStatus newStatus);

}