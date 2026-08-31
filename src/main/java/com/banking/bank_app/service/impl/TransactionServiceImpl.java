package com.banking.bank_app.service.impl;

import com.banking.bank_app.dto.TransactionResponse;
import com.banking.bank_app.repository.TransactionRepository;
import com.banking.bank_app.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    @Override
    public List<TransactionResponse> getMyTransactions(String username) {
        return transactionRepository.findAllByUsername(username)
                .stream()
                .map(transaction -> new TransactionResponse(
                        transaction.getId(),
                        transaction.getAmount(),
                        transaction.getType(),
                        transaction.getCreatedAt()
                ))
                .toList();
    }
}
