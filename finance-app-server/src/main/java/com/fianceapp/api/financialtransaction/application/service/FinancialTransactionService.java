package com.fianceapp.api.financialtransaction.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialtransaction.application.exception.FinancialTransactionNotFoundException;
import com.fianceapp.api.financialtransaction.application.model.CreateFinancialTransactionRequest;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionPageResponse;
import com.fianceapp.api.financialtransaction.application.model.FinancialTransactionResponse;
import com.fianceapp.api.financialtransaction.application.model.GetFinancialTransactionsRequest;
import com.fianceapp.api.financialtransaction.application.model.UpdateFinancialTransactionRequest;
import com.fianceapp.api.financialtransaction.application.repository.FinancialTransactionRepository;
import com.fianceapp.api.financialtransaction.application.usecase.FinancialTransactionUseCase;
import com.fianceapp.api.financialtransaction.domain.model.FinancialTransaction;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu giao dịch không được null");
        }
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        FinancialTransaction transaction = new FinancialTransaction(
                request.getUserId(),
                request.getTransactionDate(),
                request.getTransactionType(),
                request.getAmount(),
                request.getIsEssential(),
                request.getDescription(),
                now
        );
        return transactionRunner.required(() -> FinancialTransactionResponse.from(transactions.save(transaction)));
    }

    @Override
    public FinancialTransactionPageResponse getTransactions(GetFinancialTransactionsRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Yêu cầu danh sách giao dịch không được null");
        }

        requireUserId(request.getUserId());
        requireDate(request.getFromDate(), "fromDate");
        requireDate(request.getToDate(), "toDate");

        if (request.getFromDate() != null && request.getToDate() != null
                && request.getFromDate().isAfter(request.getToDate())) {
            throw new IllegalArgumentException("fromDate không được sau toDate");
        }
        if (request.getPage() < 0) {
            throw new IllegalArgumentException("page phải lớn hơn hoặc bằng 0");
        }
        if (request.getSize() < 1 || request.getSize() > 100) {
            throw new IllegalArgumentException("size phải từ 1 đến 100");
        }
        if ((long) request.getPage() * request.getSize() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Vị trí trang vượt quá giới hạn hỗ trợ");
        }

        var result = transactions.findByUserId(
                request.getUserId(),
                request.getFromDate(),
                request.getToDate(),
                request.getPage(),
                request.getSize()
        );
        return new FinancialTransactionPageResponse(result, request.getPage(), request.getSize());
    }

    @Override
    public FinancialTransactionResponse getById(Long userId, Long transactionId) {
        requireUserId(userId);
        requireTransactionId(transactionId);
        return transactions.findByIdAndUserId(transactionId, userId)
                .map(FinancialTransactionResponse::from)
                .orElseThrow(() -> new FinancialTransactionNotFoundException(transactionId));
    }

    @Override
    public FinancialTransactionResponse update(UpdateFinancialTransactionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu sửa giao dịch không được null");
        }
        requireUserId(request.getUserId());
        requireTransactionId(request.getTransactionId());
        if (!request.hasChanges()) {
            throw new IllegalArgumentException("Cần cung cấp ít nhất một trường để sửa giao dịch");
        }
        return transactionRunner.required(() -> {
            FinancialTransaction current = transactions.findByIdAndUserIdForUpdate(
                            request.getTransactionId(), request.getUserId())
                    .orElseThrow(() -> new FinancialTransactionNotFoundException(request.getTransactionId()));
            LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
            FinancialTransaction updated = new FinancialTransaction(
                    current.getId(),
                    current.getUserId(),
                    current.getImportJobId(),
                    request.isTransactionDateProvided() ? request.getTransactionDate() : current.getTransactionDate(),
                    request.isTransactionTypeProvided() ? request.getTransactionType() : current.getTransactionType(),
                    request.isAmountProvided() ? request.getAmount() : current.getAmount(),
                    request.isEssentialProvided() ? request.getIsEssential() : current.getIsEssential(),
                    current.getSource(),
                    request.isDescriptionProvided() ? request.getDescription() : current.getDescription(),
                    current.getCreatedAt(),
                    now);
            return FinancialTransactionResponse.from(transactions.save(updated));
        });
    }

    @Override
    public void delete(Long userId, Long transactionId) {
        requireUserId(userId);
        requireTransactionId(transactionId);
        transactionRunner.required(() -> {
            if (!transactions.deleteByIdAndUserId(transactionId, userId)) {
                throw new FinancialTransactionNotFoundException(transactionId);
            }
            return null;
        });
    }

    private static void requireTransactionId(Long transactionId) {
        if (transactionId == null || transactionId <= 0) {
            throw new IllegalArgumentException("ID giao dịch phải lớn hơn 0");
        }
    }

    private static void requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
    }

    private static void requireDate(LocalDate date, String field) {
        if (date != null && (date.getYear() < 1000 || date.getYear() > 9999)) {
            throw new IllegalArgumentException(field + " phải thuộc khoảng 1000-01-01 đến 9999-12-31");
        }
    }
}
