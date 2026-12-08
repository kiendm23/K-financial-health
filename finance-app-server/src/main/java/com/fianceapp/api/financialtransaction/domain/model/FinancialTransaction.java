package com.fianceapp.api.financialtransaction.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// TODO: Viết constructor tạo mới/khôi phục và kiểm tra các quy tắc nghiệp vụ.
// Constructor do Lombok sinh hiện chỉ phục vụ bộ khung, chưa kiểm tra dữ liệu.
@Getter
@AllArgsConstructor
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
}
