package com.homework.ledger.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.homework.ledger.model.LedgerTransaction;
import com.homework.ledger.model.TransactionType;

public record TransactionResponse(
        UUID id,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        Instant createdAt
) {
    public static TransactionResponse from(LedgerTransaction transaction) {
        return new TransactionResponse(
                transaction.id(),
                transaction.type(),
                transaction.amount(),
                transaction.balanceAfter(),
                transaction.createdAt()
        );
    }
}
