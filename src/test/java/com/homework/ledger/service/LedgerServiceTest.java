package com.homework.ledger.service;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.homework.ledger.exception.InsufficientBalanceException;
import com.homework.ledger.model.LedgerTransaction;
import com.homework.ledger.model.TransactionType;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Ledger Service Unit Tests")
class LedgerServiceTest {

    private LedgerService ledgerService;

    @BeforeEach
    void setUp() {
        ledgerService = new LedgerService();
    }

    @Test
    @DisplayName("Initial balance is zero")
    void initialBalanceIsZero() {
        assertEquals(BigDecimal.ZERO, ledgerService.getBalance());
    }

    @Test
    @DisplayName("Deposit increases balance by the deposited amount")
    void depositIncreasesBalance() {
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("100.00"));
        assertEquals(new BigDecimal("100.00"), ledgerService.getBalance());
    }

    @Test
    @DisplayName("Withdrawal decreases balance by the withdrawn amount")
    void withdrawalDecreasesBalance() {
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("100.00"));
        ledgerService.createTransaction(TransactionType.WITHDRAWAL, new BigDecimal("30.00"));
        assertEquals(new BigDecimal("70.00"), ledgerService.getBalance());
    }

    @Test
    @DisplayName("Withdrawal exceeding balance throws InsufficientBalanceException")
    void withdrawalExceedingBalanceThrowsException() {
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("50.00"));

        InsufficientBalanceException exception = assertThrows(
                InsufficientBalanceException.class,
                () -> ledgerService.createTransaction(TransactionType.WITHDRAWAL, new BigDecimal("100.00"))
        );

        assertEquals(new BigDecimal("50.00"), exception.getCurrentBalance());
        assertEquals(new BigDecimal("100.00"), exception.getRequestedAmount());
    }

    @Test
    @DisplayName("Transaction contains balanceAfter field")
    void transactionContainsBalanceAfter() {
        LedgerTransaction transaction = ledgerService.createTransaction(
                TransactionType.DEPOSIT, new BigDecimal("100.00"));
        assertEquals(new BigDecimal("100.00"), transaction.balanceAfter());
    }

    @Test
    @DisplayName("Transaction contains createdAt timestamp")
    void transactionContainsCreatedAt() {
        LedgerTransaction transaction = ledgerService.createTransaction(
                TransactionType.DEPOSIT, new BigDecimal("100.00"));
        assertNotNull(transaction.createdAt());
    }

    @Test
    @DisplayName("Transaction contains UUID id")
    void transactionContainsId() {
        LedgerTransaction transaction = ledgerService.createTransaction(
                TransactionType.DEPOSIT, new BigDecimal("100.00"));
        assertNotNull(transaction.id());
    }

    @Test
    @DisplayName("Transactions are recorded in history in order")
    void transactionsAreRecorded() {
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("100.00"));
        ledgerService.createTransaction(TransactionType.WITHDRAWAL, new BigDecimal("30.00"));

        var transactions = ledgerService.getTransactions();
        assertEquals(2, transactions.size());
        assertEquals(TransactionType.DEPOSIT, transactions.get(0).type());
        assertEquals(TransactionType.WITHDRAWAL, transactions.get(1).type());
    }

    @Test
    @DisplayName("Multiple deposits accumulate correctly")
    void multipleDepositsAccumulate() {
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("100.00"));
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("50.00"));
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("25.00"));

        assertEquals(new BigDecimal("175.00"), ledgerService.getBalance());
    }

    @Test
    @DisplayName("Withdrawal to exactly zero balance is allowed")
    void withdrawalToZeroIsAllowed() {
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("100.00"));
        ledgerService.createTransaction(TransactionType.WITHDRAWAL, new BigDecimal("100.00"));

        assertEquals(0, ledgerService.getBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Withdrawal from zero balance throws InsufficientBalanceException")
    void withdrawalFromZeroBalanceThrowsException() {
        assertThrows(
                InsufficientBalanceException.class,
                () -> ledgerService.createTransaction(TransactionType.WITHDRAWAL, new BigDecimal("1.00"))
        );
    }
}
