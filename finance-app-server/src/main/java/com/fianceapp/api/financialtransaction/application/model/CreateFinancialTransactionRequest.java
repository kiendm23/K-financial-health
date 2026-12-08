package com.fianceapp.api.financialtransaction.application.model;

import com.fianceapp.api.financialtransaction.domain.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class CreateFinancialTransactionRequest {
    // ID này do controller lấy từ tài khoản đăng nhập, không nhận từ HTTP body.
    private final Long userId;
    private final LocalDate transactionDate;
    private final TransactionType transactionType;
    private final BigDecimal amount;
    private final Boolean isEssential;
    private final String description;
}
