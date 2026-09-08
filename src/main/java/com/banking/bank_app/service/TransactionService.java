package com.banking.bank_app.service;

import com.banking.bank_app.dto.PagedResponse;
import com.banking.bank_app.dto.TransactionFilter;
import com.banking.bank_app.dto.TransactionResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionService {

    PagedResponse<TransactionResponse> getMyTransactions(String username, TransactionFilter transactionFilter, Pageable pageable);
}
