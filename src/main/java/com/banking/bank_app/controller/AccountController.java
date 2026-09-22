package com.banking.bank_app.controller;

import com.banking.bank_app.dto.AccountResponse;
import com.banking.bank_app.dto.IncrementRequest;
import com.banking.bank_app.dto.PagedResponse;
import com.banking.bank_app.dto.TransactionFilter;
import com.banking.bank_app.dto.TransactionResponse;
import com.banking.bank_app.dto.TransactionResultResponse;
import com.banking.bank_app.dto.TransferRequest;
import com.banking.bank_app.dto.TransferResultResponse;
import com.banking.bank_app.dto.WithdrawRequest;
import com.banking.bank_app.entity.enums.AccountStatus;
import com.banking.bank_app.entity.enums.TransactionType;
import com.banking.bank_app.service.AccountService;
import com.banking.bank_app.service.TransactionService;
import com.banking.bank_app.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;
    private final TransferService transferService;

    @GetMapping("/me")
    public AccountResponse getMyAccount(Authentication authentication) {
        return accountService.getMyAccount(authentication.getName());
    }

    @PostMapping("/me/increment")
    public TransactionResultResponse increment(Authentication authentication, @RequestBody IncrementRequest request) {
        return accountService.increment(authentication.getName(), request);
    }

    @GetMapping("/me/transactions")
    public PagedResponse<TransactionResponse> getMyTransactions(
            Authentication authentication,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        TransactionFilter filter = new TransactionFilter(type, minAmount, maxAmount, from, to);
        return transactionService.getMyTransactions(authentication.getName(), filter, pageable);
    }

    @PostMapping("/me/withdraw")
    public TransactionResultResponse withdraw(Authentication authentication, @Valid @RequestBody WithdrawRequest request) {
        return accountService.withdraw(authentication.getName(), request);
    }
    @PostMapping("/me/transfer")
    public TransferResultResponse transfer(Authentication authentication, @Valid @RequestBody TransferRequest request) {
        return transferService.transfer(authentication.getName(), request);
    }

    @PatchMapping("/{accountId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateStatus(@PathVariable Long accountId, @RequestParam AccountStatus status) {
        accountService.updateAccountStatus(accountId, status);
        return ResponseEntity.noContent().build();
    }
}