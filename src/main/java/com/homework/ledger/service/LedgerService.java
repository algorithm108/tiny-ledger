package com.homework.ledger.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import java.util.Objects;

import org.springframework.stereotype.Service;

import com.homework.ledger.exception.InsufficientBalanceException;
import com.homework.ledger.model.LedgerTransaction;
import com.homework.ledger.model.TransactionType;

@Service
public class LedgerService {

    private final List<LedgerTransaction> transactions = new ArrayList<>();
    private BigDecimal balance = BigDecimal.ZERO;
    private final Object lock = new Object();

    public LedgerTransaction createTransaction(TransactionType type, BigDecimal amount) {
        Objects.requireNonNull(type, "Transaction type must not be null");
        
        synchronized (lock) {
            BigDecimal newBalance = switch (type) {
                case DEPOSIT -> balance.add(amount);
                case WITHDRAWAL -> {
                    if (balance.compareTo(amount) < 0) {
                        throw new InsufficientBalanceException(balance, amount);
                    }
                    yield balance.subtract(amount);
                }
            };

            LedgerTransaction transaction = new LedgerTransaction(
                    UUID.randomUUID(),
                    type,
                    amount,
                    newBalance,
                    Instant.now()
            );

            balance = newBalance;
            transactions.add(transaction);

            return transaction;
        }
    }

    public BigDecimal getBalance() {
        synchronized (lock) {
            return balance;
        }
    }

    public List<LedgerTransaction> getTransactions() {
        synchronized (lock) {
            return List.copyOf(transactions);
        }
    }
}

