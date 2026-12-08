package com.fianceapp.api.financialtransaction.presentation.dto;

import com.fianceapp.api.financialtransaction.domain.model.TransactionType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateFinancialTransactionRequest {
    // TODO: Bổ sung Bean Validation; domain vẫn phải kiểm tra các quy tắc nghiệp vụ.
    // Body chỉ nhận thông tin nhập; userId/source/importJobId/id/thời gian do server quản lý.
    private LocalDate transactionDate;
    private TransactionType transactionType;
    private BigDecimal amount;
    private Boolean isEssential;
    private String description;
}
