package com.fianceapp.api.financialtransaction.presentation.controller;

import com.fianceapp.api.common.security.AuthenticatedUser;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionResponse;
import com.fianceapp.api.financialtransaction.application.usecase.FinancialTransactionUseCase;
import com.fianceapp.api.financialtransaction.presentation.dto.CreateFinancialTransactionRequest;
import org.springframework.http.ResponseEntity;

import java.util.Objects;

// TODO: Thêm @RestController và @RequestMapping("/api/financial-transactions") khi luồng đã hoàn thiện.
public class FinancialTransactionController {
    private final FinancialTransactionUseCase transactions;

    public FinancialTransactionController(FinancialTransactionUseCase transactions) {
        this.transactions = Objects.requireNonNull(transactions);
    }

    // TODO: @PostMapping; principal dùng @AuthenticationPrincipal, request dùng @Valid @RequestBody.
    public ResponseEntity<FinancialTransactionResponse> create(
            AuthenticatedUser principal, CreateFinancialTransactionRequest request) {
        // TODO: Lấy principal.id(), chuyển HTTP DTO sang application request và gọi use case.
        // TODO: Trả 201 cùng Location: /api/financial-transactions/{id}.
        throw new UnsupportedOperationException("Chưa triển khai HTTP thêm giao dịch");
    }
}
