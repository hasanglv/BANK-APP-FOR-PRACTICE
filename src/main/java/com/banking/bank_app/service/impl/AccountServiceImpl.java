package com.banking.bank_app.service.impl;

import com.banking.bank_app.dto.AccountResponse;
import com.banking.bank_app.dto.IncrementRequest;
import com.banking.bank_app.entity.Account;
import com.banking.bank_app.entity.Transaction;
import com.banking.bank_app.entity.User;
import com.banking.bank_app.entity.enums.TransactionType;
import com.banking.bank_app.exception.UserNotFoundException;
import com.banking.bank_app.repository.AccountRepository;
import com.banking.bank_app.repository.TransactionRepository;
import com.banking.bank_app.repository.UserRepository;
import com.banking.bank_app.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public AccountResponse getMyAccount(String username) {
        User user = findUserOrThrow(username);
        Account account = user.getAccount();
        return new AccountResponse(account.getId(), account.getBalance(), username);
    }

    @Override
    @Transactional
    public AccountResponse increment(String username, IncrementRequest request) {
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        User user = findUserOrThrow(username);
        Account account = user.getAccount();
        account.setBalance(account.getBalance().add(request.amount()));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(request.amount());
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);

        return new AccountResponse(account.getId(), account.getBalance(), username);
    }

    private User findUserOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
    }
}