package com.homework.ledger.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.homework.ledger.exception.InsufficientBalanceException;
import com.homework.ledger.model.TransactionType;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Ledger Service Concurrency Tests")
class LedgerServiceConcurrencyTest {

    private LedgerService ledgerService;

    @BeforeEach
    void setUp() {
        ledgerService = new LedgerService();
    }

    @Test
    @DisplayName("100 concurrent deposits result in correct total balance with no lost updates")
    void concurrentDepositsResultInCorrectBalance() throws InterruptedException {
        int threadCount = 100;
        BigDecimal depositAmount = new BigDecimal("10.00");
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    ledgerService.createTransaction(TransactionType.DEPOSIT, depositAmount);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(new BigDecimal("1000.00"), ledgerService.getBalance());
        assertEquals(threadCount, ledgerService.getTransactions().size());
    }

    @Test
    @DisplayName("50 concurrent withdrawals from 100.00 balance never overdraw")
    void concurrentWithdrawalsDoNotOverdraw() throws InterruptedException {
        ledgerService.createTransaction(TransactionType.DEPOSIT, new BigDecimal("100.00"));

        int threadCount = 50;
        BigDecimal withdrawAmount = new BigDecimal("10.00");
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<Boolean> results = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    ledgerService.createTransaction(TransactionType.WITHDRAWAL, withdrawAmount);
                    results.add(true);
                } catch (InsufficientBalanceException e) {
                    results.add(false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(ledgerService.getBalance().compareTo(BigDecimal.ZERO) >= 0);
        long successCount = results.stream().filter(b -> b).count();
        assertEquals(10, successCount);
        assertEquals(0, ledgerService.getBalance().compareTo(BigDecimal.ZERO));
    }
}
