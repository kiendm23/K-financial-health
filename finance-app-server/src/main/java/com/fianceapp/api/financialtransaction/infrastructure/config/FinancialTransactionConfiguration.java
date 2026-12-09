package com.fianceapp.api.financialtransaction.infrastructure.config;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialtransaction.application.repository.FinancialTransactionRepository;
import com.fianceapp.api.financialtransaction.application.service.FinancialTransactionService;
import com.fianceapp.api.financialtransaction.application.usecase.FinancialTransactionUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class FinancialTransactionConfiguration {
    @Bean
    public FinancialTransactionUseCase financialTransactionUseCase(
            FinancialTransactionRepository transactions, TransactionRunner transactionRunner, Clock clock) {
        return new FinancialTransactionService(transactions, transactionRunner, clock);
    }
}
