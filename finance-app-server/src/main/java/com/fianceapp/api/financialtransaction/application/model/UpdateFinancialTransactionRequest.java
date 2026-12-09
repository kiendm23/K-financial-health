package com.fianceapp.api.financialtransaction.application.model;

import com.fianceapp.api.financialtransaction.domain.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class UpdateFinancialTransactionRequest {
    private final Long userId;
    private final Long transactionId;
    private final LocalDate transactionDate;
    private final boolean transactionDateProvided;
    private final TransactionType transactionType;
    private final boolean transactionTypeProvided;
    private final BigDecimal amount;
    private final boolean amountProvided;
    private final Boolean isEssential;
    private final boolean essentialProvided;
    private final String description;
    private final boolean descriptionProvided;

    public boolean hasChanges() {
        return transactionDateProvided || transactionTypeProvided || amountProvided
                || essentialProvided || descriptionProvided;
    }
}
