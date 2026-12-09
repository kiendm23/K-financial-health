package com.fianceapp.api.financialtransaction.application.repository;

import com.fianceapp.api.financialtransaction.domain.model.FinancialTransaction;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionPage;

import java.time.LocalDate;
import java.util.Optional;

public interface FinancialTransactionRepository {
    FinancialTransaction save(FinancialTransaction transaction);

    FinancialTransactionPage findByUserId(Long userId, LocalDate fromDate, LocalDate toDate, int page, int size);

    Optional<FinancialTransaction> findByIdAndUserId(Long transactionId, Long userId);

    Optional<FinancialTransaction> findByIdAndUserIdForUpdate(Long transactionId, Long userId);

    boolean deleteByIdAndUserId(Long transactionId, Long userId);
}
