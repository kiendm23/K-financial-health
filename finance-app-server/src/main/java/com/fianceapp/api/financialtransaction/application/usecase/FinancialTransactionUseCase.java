package com.fianceapp.api.financialtransaction.application.usecase;

import com.fianceapp.api.financialtransaction.application.model.CreateFinancialTransactionRequest;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionResponse;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionPageResponse;
import com.fianceapp.api.financialtransaction.application.model.GetFinancialTransactionsRequest;
import com.fianceapp.api.financialtransaction.application.model.UpdateFinancialTransactionRequest;

public interface FinancialTransactionUseCase {
    FinancialTransactionResponse create(CreateFinancialTransactionRequest request);

    FinancialTransactionPageResponse getTransactions(GetFinancialTransactionsRequest request);

    FinancialTransactionResponse getById(Long userId, Long transactionId);

    FinancialTransactionResponse update(UpdateFinancialTransactionRequest request);

    void delete(Long userId, Long transactionId);
}
