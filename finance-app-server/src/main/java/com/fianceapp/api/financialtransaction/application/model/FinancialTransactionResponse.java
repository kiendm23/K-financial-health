package com.fianceapp.api.financialtransaction.application.model;

import com.fianceapp.api.financialtransaction.domain.model.FinancialTransaction;
import com.fianceapp.api.financialtransaction.domain.model.TransactionSource;
import com.fianceapp.api.financialtransaction.domain.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class FinancialTransactionResponse {
    private final Long id;
    private final Long userId;
    private final Long importJobId;
    private final LocalDate transactionDate;
    private final TransactionType transactionType;
    private final BigDecimal amount;
    private final Boolean isEssential;
    private final TransactionSource source;
    private final String description;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static FinancialTransactionResponse from(FinancialTransaction transaction) {
        return new FinancialTransactionResponse(transaction.getId(),
                transaction.getUserId(),
                transaction.getImportJobId(),
                transaction.getTransactionDate(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getIsEssential(),
                transaction.getSource(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt());
    }
}
