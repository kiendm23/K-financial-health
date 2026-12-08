package com.fianceapp.api.financialtransaction.infrastructure.persistence.entity;

import com.fianceapp.api.financialtransaction.domain.model.TransactionSource;
import com.fianceapp.api.financialtransaction.domain.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// TODO: Thêm @Entity/@Table(name = "financial_transactions") và mapping các cột.
// TODO: IDENTITY; amount DECIMAL(19,2); enum dạng VARCHAR; timestamp DATETIME(6).
// TODO: userId/importJobId là ID tham chiếu; không phụ thuộc entity của module user/CSV.
// Chưa thêm @Entity để bộ khung không làm Hibernate cập nhật schema.
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FinancialTransactionJpaEntity {
    private Long id;
    private Long userId;
    private Long importJobId;
    private LocalDate transactionDate;
    private TransactionType transactionType;
    private BigDecimal amount;
    private Boolean isEssential;
    private TransactionSource source;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
