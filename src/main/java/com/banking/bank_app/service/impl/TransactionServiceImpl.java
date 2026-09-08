package com.banking.bank_app.service.impl;

import com.banking.bank_app.dto.PagedResponse;
import com.banking.bank_app.dto.TransactionFilter;
import com.banking.bank_app.dto.TransactionResponse;
import com.banking.bank_app.entity.Transaction;
import com.banking.bank_app.repository.TransactionRepository;
import com.banking.bank_app.service.TransactionService;
import com.banking.bank_app.specification.TransactionSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;

    @Override
    public PagedResponse<TransactionResponse> getMyTransactions(String username, TransactionFilter filter, Pageable pageable) {
        Specification<Transaction> spec =
                Specification.where(TransactionSpecification.hasUsername(username));

        if (filter.transactionType() != null) {
            spec = spec.and(TransactionSpecification.hasType(filter.transactionType()));
        }

        if (filter.minAmount() != null) {
            spec = spec.and(TransactionSpecification.minAmount(filter.minAmount()));
        }

        if (filter.maxAmount() != null) {
            spec = spec.and(TransactionSpecification.maxAmount(filter.maxAmount()));
        }

        if (filter.from() != null) {
            spec = spec.and(TransactionSpecification.createdAfter(filter.from()));
        }

        if (filter.to() != null) {
            spec = spec.and(TransactionSpecification.createdBefore(filter.to()));
        }
        Page<Transaction> page = transactionRepository.findAll(spec, pageable);

        List<TransactionResponse> content = page.getContent().stream()
                .map(t -> new TransactionResponse(
                        t.getId(),
                        t.getAmount(),
                        t.getType(),
                        t.getCreatedAt()
                ))
                .toList();

        return new PagedResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
