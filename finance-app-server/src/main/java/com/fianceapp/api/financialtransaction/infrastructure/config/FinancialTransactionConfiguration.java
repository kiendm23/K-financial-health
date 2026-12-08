package com.fianceapp.api.financialtransaction.infrastructure.config;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialtransaction.application.repository.FinancialTransactionRepository;
import com.fianceapp.api.financialtransaction.application.service.FinancialTransactionService;
import com.fianceapp.api.financialtransaction.application.usecase.FinancialTransactionUseCase;

import java.time.Clock;

// TODO: Thêm @Configuration và @Bean khi service/adapter đã hoàn thiện.
public class FinancialTransactionConfiguration {
    public FinancialTransactionUseCase financialTransactionUseCase(
            FinancialTransactionRepository transactions, TransactionRunner transactionRunner, Clock clock) {
        return new FinancialTransactionService(transactions, transactionRunner, clock);
    }
}
