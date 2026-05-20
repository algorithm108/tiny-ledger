package com.homework.ledger.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.homework.ledger.dto.BalanceResponse;
import com.homework.ledger.dto.CreateTransactionRequest;
import com.homework.ledger.dto.ErrorResponse;
import com.homework.ledger.dto.TransactionResponse;
import com.homework.ledger.model.LedgerTransaction;
import com.homework.ledger.service.LedgerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Ledger", description = "Ledger API for managing transactions and balance")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @Operation(summary = "Create a transaction", description = "Record a deposit or withdrawal")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transaction created successfully",
                    content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request (validation error)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Insufficient balance for withdrawal",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(
            @Valid @RequestBody CreateTransactionRequest request) {
        LedgerTransaction transaction = ledgerService.createTransaction(
                request.type(),
                request.amount()
        );
        return TransactionResponse.from(transaction);
    }

    @Operation(summary = "Get current balance", description = "Returns the current ledger balance")
    @ApiResponse(responseCode = "200", description = "Current balance",
            content = @Content(schema = @Schema(implementation = BalanceResponse.class)))
    @GetMapping("/balance")
    public BalanceResponse getBalance() {
        return new BalanceResponse(ledgerService.getBalance());
    }

    @Operation(summary = "Get transaction history", description = "Returns all recorded transactions")
    @ApiResponse(responseCode = "200", description = "List of transactions",
            content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
    @GetMapping("/transactions")
    public List<TransactionResponse> getTransactions() {
        return ledgerService.getTransactions().stream()
                .map(TransactionResponse::from)
                .toList();
    }
}
