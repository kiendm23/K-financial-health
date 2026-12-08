package com.fianceapp.api.financialtransaction.application.usecase;

import com.fianceapp.api.financialtransaction.application.model.CreateFinancialTransactionRequest;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionResponse;

public interface FinancialTransactionUseCase {
    FinancialTransactionResponse create(CreateFinancialTransactionRequest request);
}
