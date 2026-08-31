package com.banking.bank_app.service;

import com.banking.bank_app.dto.TransactionResponse;

import java.util.List;

public interface TransactionService {

    List<TransactionResponse> getMyTransactions(String username);
}
