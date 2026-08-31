package com.banking.bank_app.controller;

import com.banking.bank_app.dto.AccountResponse;
import com.banking.bank_app.dto.IncrementRequest;
import com.banking.bank_app.dto.TransactionResponse;
import com.banking.bank_app.service.AccountService;
import com.banking.bank_app.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    @GetMapping("/me")
    public AccountResponse getMyAccount(Authentication authentication) {
        return accountService.getMyAccount(authentication.getName());
    }

    @PostMapping("/me/increment")
    public AccountResponse increment(Authentication authentication, @RequestBody IncrementRequest request) {
        return accountService.increment(authentication.getName(), request);
    }

    @GetMapping("/me/transactions")
    public List<TransactionResponse> getMyTransactions(Authentication authentication) {
        return transactionService.getMyTransactions(authentication.getName());
    }
}