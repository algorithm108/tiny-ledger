package com.homework.ledger.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("Ledger Controller Integration Tests")
class LedgerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /transactions with DEPOSIT increases balance")
    void depositIncreasesBalance() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": 100.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balanceAfter").value(100.00));

        mockMvc.perform(get("/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    @DisplayName("POST /transactions with WITHDRAWAL decreases balance")
    void withdrawalDecreasesBalance() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": 100.00}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "WITHDRAWAL", "amount": 30.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balanceAfter").value(70.00));

        mockMvc.perform(get("/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(70.00));
    }

    @Test
    @DisplayName("POST /transactions with WITHDRAWAL exceeding balance returns 409 Conflict")
    void withdrawalCannotExceedBalance() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": 50.00}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "WITHDRAWAL", "amount": 100.00}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_BALANCE"));

        mockMvc.perform(get("/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(50.00));
    }

    @Test
    @DisplayName("POST /transactions with zero amount returns 400 Bad Request")
    void zeroAmountIsRejected() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(containsString("Amount must be greater than zero"))));
    }

    @Test
    @DisplayName("POST /transactions with negative amount returns 400 Bad Request")
    void negativeAmountIsRejected() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": -50.00}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(containsString("Amount must be greater than zero"))));
    }

    @Test
    @DisplayName("GET /transactions returns all recorded movements in order")
    void transactionHistoryContainsRecordedMovements() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": 200.00}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "WITHDRAWAL", "amount": 50.00}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$[0].amount").value(200.00))
                .andExpect(jsonPath("$[1].type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$[1].amount").value(50.00));
    }

    @Test
    @DisplayName("POST /transactions response contains id, type, amount, balanceAfter, createdAt")
    void transactionResponseContainsAllFields() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": 75.50}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(75.50))
                .andExpect(jsonPath("$.balanceAfter").value(75.50))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("POST /transactions with missing type returns 400 Bad Request")
    void missingTypeIsRejected() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 100.00}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(containsString("Transaction type is required"))));
    }

    @Test
    @DisplayName("POST /transactions with missing amount returns 400 Bad Request")
    void missingAmountIsRejected() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(containsString("Amount is required"))));
    }

    @Test
    @DisplayName("POST /transactions with more than 2 decimal places returns 400 Bad Request")
    void amountWithMoreThanTwoDecimalPlacesIsRejected() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "DEPOSIT", "amount": 100.123}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(containsString("no more than 2 decimal places"))));
    }

    @Test
    @DisplayName("GET /balance with no transactions returns zero")
    void emptyBalanceIsZero() throws Exception {
        mockMvc.perform(get("/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(0));
    }

    @Test
    @DisplayName("GET /transactions with no transactions returns empty list")
    void emptyTransactionHistoryReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("POST /transactions with invalid type returns 400 Bad Request with usage hint")
    void invalidTransactionTypeIsRejected() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "TRANSFER", "amount": 100.00}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body. Check 'type' (DEPOSIT, WITHDRAWAL) and 'amount' format."));
    }
}
