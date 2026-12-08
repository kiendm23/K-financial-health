package com.fianceapp.api.financialtransaction.application.repository;

import com.fianceapp.api.financialtransaction.domain.model.FinancialTransaction;

public interface FinancialTransactionRepository {
    FinancialTransaction save(FinancialTransaction transaction);
}
