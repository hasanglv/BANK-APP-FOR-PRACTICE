package com.banking.bank_app.service.impl;

import com.banking.bank_app.dto.TransferRequest;
import com.banking.bank_app.dto.TransferResultResponse;
import com.banking.bank_app.entity.Account;
import com.banking.bank_app.entity.Transaction;
import com.banking.bank_app.entity.User;
import com.banking.bank_app.entity.enums.AccountStatus;
import com.banking.bank_app.entity.enums.TransactionType;
import com.banking.bank_app.exception.AccountNotActiveException;
import com.banking.bank_app.exception.DailyLimitExceededException;
import com.banking.bank_app.exception.InsufficientFundsException;
import com.banking.bank_app.exception.UserNotFoundException;
import com.banking.bank_app.repository.AccountRepository;
import com.banking.bank_app.repository.TransactionRepository;
import com.banking.bank_app.repository.UserRepository;
import com.banking.bank_app.service.AuditLogService;
import com.banking.bank_app.service.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditLogService auditLogService;

    private static final BigDecimal DAILY_TRANSFER_LIMIT = new BigDecimal("5000.00");

    @Override
    @Transactional // REQUIRED (default) — bu, əsas "biznes tranzaksiyasıdır"
    public TransferResultResponse transfer(String fromUsername, TransferRequest request) {

        // 1. Cəhd, əməliyyat başlamazdan ƏVVƏL loglanır.
        //    REQUIRES_NEW sayəsində bu, ayrıca commit olunur —
        //    aşağıda hər hansı exception atılsa belə, bu log DB-də qalacaq.
        auditLogService.logAttempt(fromUsername, request.toUsername(), request.amount());

        try {
            TransferResultResponse result = doTransfer(fromUsername, request);

            // 2. Uğur da ayrıca loglanır (əsas tranzaksiya ilə eyni anda commit olunmasa da,
            //    onsuz da uğurlu getdiyi üçün fərq yaratmır — amma consistency üçün eyni yanaşma).
            auditLogService.logResult(fromUsername, request.toUsername(), request.amount(), true, null);
            return result;

        } catch (InsufficientFundsException | UserNotFoundException ex) {
            // 3. Uğursuzluq da ayrıca loglanır — bu, REQUIRES_NEW-un ƏSAS FAYDASIdır:
            //    əsas tranzaksiya rollback olacaq, amma bu log QALACAQ.
            auditLogService.logResult(fromUsername, request.toUsername(), request.amount(), false, ex.getMessage());
            throw ex; // exception-u yenidən at ki, əsas tranzaksiya rollback olsun
        }
    }

    private TransferResultResponse doTransfer(String fromUsername, TransferRequest request) {
        if (fromUsername.equals(request.toUsername())) {
            throw new IllegalArgumentException("Özünə köçürmə etmək olmaz");
        }
        ensureWithinDailyLimit(fromUsername,request.amount());
        // VACİB: hesabları HƏMİŞƏ eyni sırada (məs. username-ə görə əlifba sırası) kilidlə.
        // Əks halda "deadlock" yarana bilər (aşağıda izah edirəm).
        String first = fromUsername.compareTo(request.toUsername()) < 0 ? fromUsername : request.toUsername();
        String second = fromUsername.compareTo(request.toUsername()) < 0 ? request.toUsername() : fromUsername;

        Account firstAccount = accountRepository.findByUsernameForUpdate(first)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + first));
        Account secondAccount = accountRepository.findByUsernameForUpdate(second)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + second));

        Account fromAccount = first.equals(fromUsername) ? firstAccount : secondAccount;
        Account toAccount = first.equals(fromUsername) ? secondAccount : firstAccount;
        ensureAccountActive(fromAccount);
        ensureAccountActive(toAccount);

        BigDecimal newFromBalance = fromAccount.getBalance().subtract(request.amount());
        if (newFromBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException(
                    "Balans kifayət etmir. Mövcud: %s, tələb olunan: %s"
                            .formatted(fromAccount.getBalance(), request.amount()));
        }

        fromAccount.setBalance(newFromBalance);
        toAccount.setBalance(toAccount.getBalance().add(request.amount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        recordTransaction(fromAccount, request.amount(), TransactionType.TRANSFER_OUT);
        recordTransaction(toAccount, request.amount(), TransactionType.TRANSFER_IN);

        log.info("Transfer: {} -> {}, amount={}, fromNewBalance={}",
                fromUsername, request.toUsername(), request.amount(), newFromBalance);

        return new TransferResultResponse(fromUsername, request.toUsername(), request.amount(), newFromBalance);
    }

    private void recordTransaction(Account account, BigDecimal amount, TransactionType type) {
        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    private User findUserOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
    }
    private void ensureAccountActive(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException(
                    "Hesab aktiv deyil (status: %s). Əməliyyat aparıla bilməz.".formatted(account.getStatus()), HttpStatus.CONFLICT);
        }
    }
    private void ensureWithinDailyLimit(String  username,BigDecimal amount){
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        BigDecimal alreadyTransfferedToday = transactionRepository.sumTransferOutSince(username, since);
        BigDecimal totalAfterThisTransfer = alreadyTransfferedToday.add(amount);

        if(totalAfterThisTransfer.compareTo(DAILY_TRANSFER_LIMIT)>0){
            throw new DailyLimitExceededException(
                    "Günlük transfer limiti aşılıb. Son 24 saatda köçürülüb: %s, limit: %s"
                            .formatted(alreadyTransfferedToday, DAILY_TRANSFER_LIMIT),HttpStatus.BAD_REQUEST);

        }


    }
}