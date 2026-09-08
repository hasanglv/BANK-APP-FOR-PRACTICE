package com.banking.bank_app.specification;

import com.banking.bank_app.entity.Account;
import com.banking.bank_app.entity.Transaction;
import com.banking.bank_app.entity.User;
import com.banking.bank_app.entity.enums.TransactionType;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionSpecification {

    private TransactionSpecification() {
    }

    public static Specification<Transaction> hasUsername(String username) {
        return ((root, query, cb) -> {
            Join<Transaction, Account> accountJoin = root.join("account");
            Join<Account, User> userJoin = accountJoin.join("user");
            return cb.equal(userJoin.get("username"), username);

        });
    }

    public static Specification<Transaction> hasType(TransactionType type) {
        if (type == null) return null; // null = "bu filtri tətbiq etmə"
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }


    public static Specification<Transaction> minAmount(BigDecimal min) {
        if (min == null) return null;
        return (((root, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(root.get("amount"), min)));
    }

    public static Specification<Transaction> maxAmount(BigDecimal max) {
        if (max == null) return null;
        return (((root, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(root.get("amount"), max)));
    }

    public static Specification<Transaction> createdAfter(LocalDateTime from) {
        if (from == null) return null;
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<Transaction> createdBefore(LocalDateTime to) {
        if (to == null) return null;
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }

}
