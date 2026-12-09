package com.fianceapp.api.financialtransaction.presentation.controller;

import com.fianceapp.api.common.security.AuthenticatedUser;
import com.fianceapp.api.financialtransaction.application.model.CreateFinancialTransactionRequest;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionResponse;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionPageResponse;
import com.fianceapp.api.financialtransaction.application.model.GetFinancialTransactionsRequest;
import com.fianceapp.api.financialtransaction.application.model.UpdateFinancialTransactionRequest;
import com.fianceapp.api.financialtransaction.application.usecase.FinancialTransactionUseCase;
import com.fianceapp.api.financialtransaction.presentation.dto.CreateFinancialTransactionHttpRequest;
import com.fianceapp.api.financialtransaction.presentation.dto.UpdateFinancialTransactionHttpRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.Objects;

@RestController
@RequestMapping("/api/financial-transactions")
@PreAuthorize("isAuthenticated()")
public class FinancialTransactionController {
    private final FinancialTransactionUseCase transactions;

    public FinancialTransactionController(FinancialTransactionUseCase transactions) {
        this.transactions = Objects.requireNonNull(transactions);
    }

    @PostMapping
    public ResponseEntity<FinancialTransactionResponse> create(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateFinancialTransactionHttpRequest request) {
        CreateFinancialTransactionRequest applicationRequest = new CreateFinancialTransactionRequest(
                requireUserId(principal),
                request.getTransactionDate(),
                request.getTransactionType(),
                request.getAmount(),
                request.getIsEssential(),
                request.getDescription());
        FinancialTransactionResponse response = transactions.create(applicationRequest);

        return ResponseEntity.created(URI.create("/api/financial-transactions/" + response.getId())).body(response);
    }

    @GetMapping
    public ResponseEntity<FinancialTransactionPageResponse> getTransactions(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(name = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        GetFinancialTransactionsRequest request = new GetFinancialTransactionsRequest(
                requireUserId(principal),
                fromDate,
                toDate,
                page,
                size);
        return ResponseEntity.ok(transactions.getTransactions(request));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<FinancialTransactionResponse> getById(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("transactionId") Long transactionId) {
        return ResponseEntity.ok(transactions.getById(requireUserId(principal), transactionId));
    }

    @PatchMapping("/{transactionId}")
    public ResponseEntity<FinancialTransactionResponse> update(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("transactionId") Long transactionId,
            @RequestBody UpdateFinancialTransactionHttpRequest request) {
        UpdateFinancialTransactionRequest applicationRequest = new UpdateFinancialTransactionRequest(
                requireUserId(principal),
                transactionId,
                request.getTransactionDate(),
                request.isTransactionDateProvided(),
                request.getTransactionType(),
                request.isTransactionTypeProvided(),
                request.getAmount(),
                request.isAmountProvided(),
                request.getIsEssential(),
                request.isEssentialProvided(),
                request.getDescription(),
                request.isDescriptionProvided());
        return ResponseEntity.ok(transactions.update(applicationRequest));
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("transactionId") Long transactionId) {
        transactions.delete(requireUserId(principal), transactionId);
        return ResponseEntity.noContent().build();
    }

    private Long requireUserId(AuthenticatedUser principal) {
        if (principal == null) {
            throw new AuthenticationCredentialsNotFoundException("Vui lòng đăng nhập để tiếp tục.");
        }
        return principal.id();
    }
}
