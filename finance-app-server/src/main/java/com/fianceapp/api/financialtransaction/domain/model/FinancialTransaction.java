package com.fianceapp.api.financialtransaction.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public final class FinancialTransaction {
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

    public FinancialTransaction(Long userId, LocalDate transactionDate, TransactionType transactionType,
                                BigDecimal amount, Boolean isEssential, String description,
                                LocalDateTime createdAt) {
        this(null, userId, null, transactionDate, transactionType, amount, isEssential,
                TransactionSource.MANUAL, description, createdAt, createdAt);
    }

    public FinancialTransaction(Long id, Long userId, Long importJobId, LocalDate transactionDate,
                                TransactionType transactionType, BigDecimal amount, Boolean isEssential,
                                TransactionSource source, String description, LocalDateTime createdAt,
                                LocalDateTime updatedAt) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID giao dịch phải lớn hơn 0");
        }
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
        if (importJobId != null && importJobId <= 0) {
            throw new IllegalArgumentException("ID lần nhập dữ liệu phải lớn hơn 0");
        }
        if (transactionDate == null) {
            throw new IllegalArgumentException("Ngày giao dịch không được để trống");
        }
        if (transactionDate.getYear() < 1000 || transactionDate.getYear() > 9999) {
            throw new IllegalArgumentException("Ngày giao dịch phải thuộc khoảng 1000-01-01 đến 9999-12-31");
        }
        if (transactionType == null) {
            throw new IllegalArgumentException("Loại giao dịch không được để trống");
        }
        if (transactionType != TransactionType.EXPENSE && isEssential != null) {
            throw new IllegalArgumentException("Chỉ khoản chi mới được phân loại chi thiết yếu");
        }
        if (source == null) {
            throw new IllegalArgumentException("Nguồn giao dịch không được để trống");
        }
        if (source == TransactionSource.MANUAL && importJobId != null) {
            throw new IllegalArgumentException("Giao dịch nhập thủ công không được gắn lần nhập CSV");
        }
        if (description != null && description.codePointCount(0, description.length()) > 500) {
            throw new IllegalArgumentException("Mô tả không được vượt quá 500 ký tự");
        }
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Thời điểm tạo và cập nhật không được để trống");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Thời điểm cập nhật không được trước thời điểm tạo");
        }
        this.id = id;
        this.userId = userId;
        this.importJobId = importJobId;
        this.transactionDate = transactionDate;
        this.transactionType = transactionType;
        this.amount = requireAmount(amount);
        this.isEssential = isEssential;
        this.source = source;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private static BigDecimal requireAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
        }
        BigDecimal normalized = amount.stripTrailingZeros();
        long integerDigits = (long) normalized.precision() - normalized.scale();
        if (integerDigits > 17 || normalized.scale() > 2) {
            throw new IllegalArgumentException("Số tiền chỉ được có tối đa 17 chữ số phần nguyên và 2 chữ số thập phân có nghĩa");
        }
        return amount.setScale(2);
    }
}
