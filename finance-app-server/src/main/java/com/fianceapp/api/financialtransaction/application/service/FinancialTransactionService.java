package com.fianceapp.api.financialtransaction.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialtransaction.application.model.CreateFinancialTransactionRequest;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionResponse;
import com.fianceapp.api.financialtransaction.application.repository.FinancialTransactionRepository;
import com.fianceapp.api.financialtransaction.application.usecase.FinancialTransactionUseCase;

import java.time.Clock;
import java.util.Objects;

public class FinancialTransactionService implements FinancialTransactionUseCase {
    private final FinancialTransactionRepository transactions;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public FinancialTransactionService(FinancialTransactionRepository transactions,
                                       TransactionRunner transactionRunner, Clock clock) {
        this.transactions = Objects.requireNonNull(transactions);
        this.transactionRunner = Objects.requireNonNull(transactionRunner);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public FinancialTransactionResponse create(CreateFinancialTransactionRequest request) {
        // TODO: Kiểm tra request/userId, tạo domain với source=MANUAL, importJobId=null.
        // TODO: Lấy thời gian từ Clock; lưu và ánh xạ response trong transactionRunner.required.
        throw new UnsupportedOperationException("Chưa triển khai use case thêm giao dịch");
    }
}
