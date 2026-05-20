package com.homework.ledger.dto;

import java.math.BigDecimal;

import com.homework.ledger.model.TransactionType;
import com.homework.ledger.validation.MaxDecimalPlaces;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request to create a transaction")
public record CreateTransactionRequest(
        
        @NotNull(message = "Transaction type is required. Supported types: DEPOSIT, WITHDRAWAL")
        @Schema(description = "Transaction type", example = "DEPOSIT")
        TransactionType type,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        @MaxDecimalPlaces(value = 2, message = "Amount must have no more than 2 decimal places")
        @Schema(description = "Transaction amount", example = "100.00")
        BigDecimal amount
) {}
