package com.banking.bank_app.service.impl;

import com.banking.bank_app.dto.AccountResponse;
import com.banking.bank_app.dto.IncrementRequest;
import com.banking.bank_app.dto.TransactionResultResponse;
import com.banking.bank_app.dto.WithdrawRequest;
import com.banking.bank_app.entity.Account;
import com.banking.bank_app.entity.Transaction;
import com.banking.bank_app.entity.User;
import com.banking.bank_app.entity.enums.AccountStatus;
import com.banking.bank_app.entity.enums.TransactionType;
import com.banking.bank_app.exception.AccountNotActiveException;
import com.banking.bank_app.exception.AccountNotFound;
import com.banking.bank_app.exception.InsufficientFundsException;
import com.banking.bank_app.exception.UserNotFoundException;
import com.banking.bank_app.repository.AccountRepository;
import com.banking.bank_app.repository.TransactionRepository;
import com.banking.bank_app.repository.UserRepository;
import com.banking.bank_app.service.AccountService;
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
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("10.00");


    @Override
    public AccountResponse getMyAccount(String username) {
        User user = findUserOrThrow(username);
        Account account = user.getAccount();
        return new AccountResponse(account.getId(), account.getBalance(), username);
    }

    @Override
    @Transactional
    public TransactionResultResponse increment(String username, IncrementRequest request) {
        validatePositiveAmount(request.amount());

        User user = findUserOrThrow(username);
        Account account = user.getAccount();

        account.setBalance(account.getBalance().add(request.amount()));
        accountRepository.save(account);

        recordTransaction(account, request.amount(), TransactionType.DEPOSIT);

        log.info("Deposit: user={}, amount={}, newBalance={}", username, request.amount(), account.getBalance());
        return new TransactionResultResponse(username, request.amount(), account.getBalance());
    }
    @Override
    @Transactional
    public TransactionResultResponse withdraw(String username, WithdrawRequest request) {
        validatePositiveAmount(request.amount());

        // findUserOrThrow + user.getAccount() ƏVƏZİNƏ,
        // birbaşa kilidli sorğu istifadə edirik.
        Account account = accountRepository.findByUsernameForUpdate(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        ensureAccountActive(account);

        BigDecimal newBalance = account.getBalance().subtract(request.amount());

        if (newBalance.compareTo(MINIMUM_BALANCE) < 0) {
            throw new InsufficientFundsException(
                    "Əməliyyatdan sonra balans minimum tələb olunan %s AZN-dən aşağı düşür. Mövcud: %s, tələb olunan: %s"
                            .formatted(MINIMUM_BALANCE, account.getBalance(), request.amount()));
        }

        account.setBalance(newBalance);
        accountRepository.save(account);

        recordTransaction(account, request.amount(), TransactionType.WITHDRAWAL);

        log.info("Withdraw: user={}, amount={}, newBalance={}", username, request.amount(), newBalance);
        return new TransactionResultResponse(username, request.amount(), newBalance);
    }

    @Override
    public void updateAccountStatus(Long accountId, AccountStatus newStatus) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFound("Hesab tapılmadı: " + accountId));
        account.setStatus(newStatus);
        accountRepository.save(account);
        log.info("Account {} status changed to {}", accountId, newStatus);


    }


    // increment və withdraw-da təkrarlanan "Transaction yarat + saxla" məntiqi
    // buraya çıxarıldı — hər ikisi eyni 5 sətri kopyalamasın deyə.
    private void recordTransaction(Account account, BigDecimal amount, TransactionType type) {
        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    // increment və withdraw-un ikisi də "amount müsbət olmalıdır" yoxlamasına
    // ehtiyac duyur — bunu da bir yerdə saxlayırıq.
    private void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    private User findUserOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
    }

    private void ensureAccountActive(Account account){
        if (account.getStatus() != AccountStatus.ACTIVE){
            throw new AccountNotActiveException(
            "Hesab aktiv deyil (status: %s). Əməliyyat aparıla bilməz.".formatted(account.getStatus()), HttpStatus.CONFLICT);
        }
    }
}